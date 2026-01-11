package com.community.servlet;

import com.community.dao.VisitorDao;
import com.community.model.Visitor;
import com.community.util.JsonResponse;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Timestamp;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

/**
 * 访客Servlet
 */
@WebServlet(name = "VisitorServlet", urlPatterns = {"/api/visitor/*"})
public class VisitorServlet extends HttpServlet {
    private VisitorDao visitorDao = new VisitorDao();
    private Gson gson = new GsonBuilder().setDateFormat("yyyy-MM-dd HH:mm:ss").create();
    private SimpleDateFormat dateTimeFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setContentType("application/json;charset=UTF-8");

        String pathInfo = req.getPathInfo();
        PrintWriter out = resp.getWriter();

        if ("/list".equals(pathInfo)) {
            handleList(req, out);
        } else if ("/all".equals(pathInfo)) {
            handleAllList(req, out);
        } else if ("/detail".equals(pathInfo)) {
            handleDetail(req, out);
        } else {
            out.print(JsonResponse.error("未知的请求路径").toJson());
        }
        out.flush();
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setContentType("application/json;charset=UTF-8");

        String pathInfo = req.getPathInfo();
        PrintWriter out = resp.getWriter();

        if ("/register".equals(pathInfo)) {
            handleRegister(req, out);
        } else {
            out.print(JsonResponse.error("未知的请求路径").toJson());
        }
        out.flush();
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setContentType("application/json;charset=UTF-8");

        String pathInfo = req.getPathInfo();
        PrintWriter out = resp.getWriter();

        if ("/approve".equals(pathInfo)) {
            handleApprove(req, out);
        } else if ("/reject".equals(pathInfo)) {
            handleReject(req, out);
        } else if ("/leave".equals(pathInfo)) {
            handleLeave(req, out);
        } else {
            out.print(JsonResponse.error("未知的请求路径").toJson());
        }
        out.flush();
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setContentType("application/json;charset=UTF-8");

        String pathInfo = req.getPathInfo();
        PrintWriter out = resp.getWriter();

        if (pathInfo != null && pathInfo.matches("/\\d+")) {
            handleDelete(req, out, pathInfo);
        } else {
            out.print(JsonResponse.error("未知的请求路径").toJson());
        }
        out.flush();
    }

    private void handleList(HttpServletRequest req, PrintWriter out) {
        Integer userId = (Integer) req.getAttribute("userId");
        String status = req.getParameter("status");

        List<Visitor> visitors;
        if (status != null && !status.isEmpty()) {
            visitors = visitorDao.findByStatus(status);
            visitors.removeIf(v -> !v.getUserId().equals(userId));
        } else {
            visitors = visitorDao.findByUserId(userId);
        }

        out.print(JsonResponse.success(visitors).toJson());
    }

    private void handleAllList(HttpServletRequest req, PrintWriter out) {
        String status = req.getParameter("status");

        List<Visitor> visitors;
        if (status != null && !status.isEmpty()) {
            visitors = visitorDao.findByStatus(status);
        } else {
            visitors = visitorDao.findAll();
        }

        out.print(JsonResponse.success(visitors).toJson());
    }

    private void handleDetail(HttpServletRequest req, PrintWriter out) {
        String idStr = req.getParameter("id");
        if (idStr == null || idStr.isEmpty()) {
            out.print(JsonResponse.error("缺少参数id").toJson());
            return;
        }

        Integer id = Integer.parseInt(idStr);
        Visitor visitor = visitorDao.findById(id);

        if (visitor != null) {
            out.print(JsonResponse.success(visitor).toJson());
        } else {
            out.print(JsonResponse.error("访客记录不存在").toJson());
        }
    }

    private void handleRegister(HttpServletRequest req, PrintWriter out) throws IOException {
        Integer userId = (Integer) req.getAttribute("userId");
        JsonObject json = gson.fromJson(getRequestBody(req), JsonObject.class);

        String visitorName = json.get("visitorName").getAsString();
        String visitorPhone = json.get("visitorPhone").getAsString();
        String visitorIdCard = json.has("visitorIdCard") ? json.get("visitorIdCard").getAsString() : "";
        String visitReason = json.has("visitReason") ? json.get("visitReason").getAsString() : "";
        String visitDateStr = json.get("visitDate").getAsString();

        try {
            Date visitDate = dateTimeFormat.parse(visitDateStr);

            Visitor visitor = new Visitor();
            visitor.setUserId(userId);
            visitor.setVisitorName(visitorName);
            visitor.setVisitorPhone(visitorPhone);
            visitor.setVisitorIdCard(visitorIdCard);
            visitor.setVisitReason(visitReason);
            visitor.setVisitDate(new Timestamp(visitDate.getTime()));
            visitor.setStatus("pending");

            if (visitorDao.insert(visitor)) {
                out.print(JsonResponse.success("登记成功").toJson());
            } else {
                out.print(JsonResponse.error("登记失败").toJson());
            }
        } catch (ParseException e) {
            out.print(JsonResponse.error("日期格式错误").toJson());
        }
    }

    private void handleApprove(HttpServletRequest req, PrintWriter out) throws IOException {
        JsonObject json = gson.fromJson(getRequestBody(req), JsonObject.class);
        Integer id = json.get("id").getAsInt();

        if (visitorDao.updateStatus(id, "approved")) {
            out.print(JsonResponse.success("审批通过").toJson());
        } else {
            out.print(JsonResponse.error("操作失败").toJson());
        }
    }

    private void handleReject(HttpServletRequest req, PrintWriter out) throws IOException {
        JsonObject json = gson.fromJson(getRequestBody(req), JsonObject.class);
        Integer id = json.get("id").getAsInt();

        if (visitorDao.updateStatus(id, "rejected")) {
            out.print(JsonResponse.success("已拒绝").toJson());
        } else {
            out.print(JsonResponse.error("操作失败").toJson());
        }
    }

    private void handleLeave(HttpServletRequest req, PrintWriter out) throws IOException {
        JsonObject json = gson.fromJson(getRequestBody(req), JsonObject.class);
        Integer id = json.get("id").getAsInt();

        Timestamp leaveDate = new Timestamp(System.currentTimeMillis());
        if (visitorDao.setLeaveDate(id, leaveDate)) {
            out.print(JsonResponse.success("登记离开成功").toJson());
        } else {
            out.print(JsonResponse.error("操作失败").toJson());
        }
    }

    private void handleDelete(HttpServletRequest req, PrintWriter out, String pathInfo) {
        Integer id = Integer.parseInt(pathInfo.substring(1));

        if (visitorDao.delete(id)) {
            out.print(JsonResponse.success("删除成功").toJson());
        } else {
            out.print(JsonResponse.error("删除失败").toJson());
        }
    }

    private String getRequestBody(HttpServletRequest req) throws IOException {
        StringBuilder sb = new StringBuilder();
        BufferedReader reader = req.getReader();
        String line;
        while ((line = reader.readLine()) != null) {
            sb.append(line);
        }
        return sb.toString();
    }
}
