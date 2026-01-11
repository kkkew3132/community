package com.community.servlet;

import com.community.dao.RepairDao;
import com.community.model.Repair;
import com.community.util.JsonResponse;
import com.google.gson.Gson;
import com.google.gson.JsonObject;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 报修Servlet
 */
@WebServlet(name = "RepairServlet", urlPatterns = {"/api/repair/*"})
public class RepairServlet extends HttpServlet {
    private RepairDao repairDao = new RepairDao();
    private Gson gson = new Gson();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setContentType("application/json;charset=UTF-8");

        String pathInfo = req.getPathInfo();
        PrintWriter out = resp.getWriter();

        if ("/submit".equals(pathInfo)) {
            handleSubmit(req, out);
        } else {
            out.print(JsonResponse.error("未知的请求路径").toJson());
        }
        out.flush();
    }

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
        } else if ("/my-work".equals(pathInfo)) {
            handleMyWork(req, out);
        } else if ("/detail".equals(pathInfo)) {
            handleDetail(req, out);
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

        if ("/status".equals(pathInfo)) {
            handleUpdateStatus(req, out);
        } else if ("/rating".equals(pathInfo)) {
            handleAddRating(req, out);
        } else if ("/assign".equals(pathInfo)) {
            handleAssign(req, out);
        } else {
            out.print(JsonResponse.error("未知的请求路径").toJson());
        }
        out.flush();
    }

    private void handleSubmit(HttpServletRequest req, PrintWriter out) throws IOException {
        Integer userId = (Integer) req.getAttribute("userId");
        JsonObject json = gson.fromJson(getRequestBody(req), JsonObject.class);

        String title = json.get("title").getAsString();
        String description = json.get("description").getAsString();
        String category = json.get("category").getAsString();
        String location = json.get("location").getAsString();
        String images = json.has("images") ? json.get("images").getAsString() : "";

        Repair repair = new Repair();
        repair.setUserId(userId);
        repair.setTitle(title);
        repair.setDescription(description);
        repair.setCategory(category);
        repair.setLocation(location);
        repair.setImages(images);
        repair.setStatus("pending");

        if (repairDao.insert(repair)) {
            Map<String, Object> data = new HashMap<>();
            data.put("id", repair.getId());
            out.print(JsonResponse.success("报修申请提交成功", data).toJson());
        } else {
            out.print(JsonResponse.error("提交失败").toJson());
        }
    }

    private void handleList(HttpServletRequest req, PrintWriter out) {
        Integer userId = (Integer) req.getAttribute("userId");
        String status = req.getParameter("status");

        List<Repair> repairs;
        if (status != null && !status.isEmpty()) {
            repairs = repairDao.findByStatus(status);
            // 只返回当前用户的
            repairs.removeIf(r -> !r.getUserId().equals(userId));
        } else {
            repairs = repairDao.findByUserId(userId);
        }

        out.print(JsonResponse.success(repairs).toJson());
    }

    private void handleAllList(HttpServletRequest req, PrintWriter out) {
        String status = req.getParameter("status");

        List<Repair> repairs;
        if (status != null && !status.isEmpty()) {
            repairs = repairDao.findByStatus(status);
        } else {
            repairs = repairDao.findAll();
        }

        out.print(JsonResponse.success(repairs).toJson());
    }

    private void handleMyWork(HttpServletRequest req, PrintWriter out) {
        Integer userId = (Integer) req.getAttribute("userId");
        List<Repair> repairs = repairDao.findByHandlerId(userId);
        out.print(JsonResponse.success(repairs).toJson());
    }

    private void handleDetail(HttpServletRequest req, PrintWriter out) {
        String idStr = req.getParameter("id");
        if (idStr == null || idStr.isEmpty()) {
            out.print(JsonResponse.error("缺少参数id").toJson());
            return;
        }

        Integer id = Integer.parseInt(idStr);
        Repair repair = repairDao.findById(id);

        if (repair != null) {
            out.print(JsonResponse.success(repair).toJson());
        } else {
            out.print(JsonResponse.error("报修记录不存在").toJson());
        }
    }

    private void handleUpdateStatus(HttpServletRequest req, PrintWriter out) throws IOException {
        JsonObject json = gson.fromJson(getRequestBody(req), JsonObject.class);
        Integer id = json.get("id").getAsInt();
        String status = json.get("status").getAsString();

        if (repairDao.updateStatus(id, status)) {
            out.print(JsonResponse.success("状态更新成功").toJson());
        } else {
            out.print(JsonResponse.error("更新失败").toJson());
        }
    }

    private void handleAddRating(HttpServletRequest req, PrintWriter out) throws IOException {
        JsonObject json = gson.fromJson(getRequestBody(req), JsonObject.class);
        Integer id = json.get("id").getAsInt();
        Integer rating = json.get("rating").getAsInt();
        String comment = json.has("comment") ? json.get("comment").getAsString() : "";

        if (repairDao.addRating(id, rating, comment)) {
            out.print(JsonResponse.success("评价成功").toJson());
        } else {
            out.print(JsonResponse.error("评价失败").toJson());
        }
    }

    private void handleAssign(HttpServletRequest req, PrintWriter out) throws IOException {
        JsonObject json = gson.fromJson(getRequestBody(req), JsonObject.class);
        Integer id = json.get("id").getAsInt();
        Integer handlerId = json.get("handlerId").getAsInt();

        if (repairDao.assignHandler(id, handlerId)) {
            out.print(JsonResponse.success("分配成功").toJson());
        } else {
            out.print(JsonResponse.error("分配失败").toJson());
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
