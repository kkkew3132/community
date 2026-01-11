package com.community.servlet;

import com.community.dao.PropertyFeeDao;
import com.community.model.PropertyFee;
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
import java.math.BigDecimal;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

/**
 * 物业费用Servlet
 */
@WebServlet(name = "PropertyFeeServlet", urlPatterns = {"/api/fee/*"})
public class PropertyFeeServlet extends HttpServlet {
    private PropertyFeeDao feeDao = new PropertyFeeDao();
    private Gson gson = new GsonBuilder().setDateFormat("yyyy-MM-dd").create();
    private SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");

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

        if ("/create".equals(pathInfo)) {
            handleCreate(req, out);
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

        if ("/pay".equals(pathInfo)) {
            handlePay(req, out);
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

        List<PropertyFee> fees;
        if (status != null && !status.isEmpty()) {
            fees = feeDao.findByStatus(status);
            fees.removeIf(f -> !f.getUserId().equals(userId));
        } else {
            fees = feeDao.findByUserId(userId);
        }

        out.print(JsonResponse.success(fees).toJson());
    }

    private void handleAllList(HttpServletRequest req, PrintWriter out) {
        String status = req.getParameter("status");

        List<PropertyFee> fees;
        if (status != null && !status.isEmpty()) {
            fees = feeDao.findByStatus(status);
        } else {
            fees = feeDao.findAll();
        }

        out.print(JsonResponse.success(fees).toJson());
    }

    private void handleDetail(HttpServletRequest req, PrintWriter out) {
        String idStr = req.getParameter("id");
        if (idStr == null || idStr.isEmpty()) {
            out.print(JsonResponse.error("缺少参数id").toJson());
            return;
        }

        Integer id = Integer.parseInt(idStr);
        PropertyFee fee = feeDao.findById(id);

        if (fee != null) {
            out.print(JsonResponse.success(fee).toJson());
        } else {
            out.print(JsonResponse.error("费用记录不存在").toJson());
        }
    }

    private void handleCreate(HttpServletRequest req, PrintWriter out) throws IOException {
        JsonObject json = gson.fromJson(getRequestBody(req), JsonObject.class);

        Integer userId = json.get("userId").getAsInt();
        String feeType = json.get("feeType").getAsString();
        BigDecimal amount = json.get("amount").getAsBigDecimal();
        String period = json.get("period").getAsString();
        String dueDateStr = json.get("dueDate").getAsString();

        try {
            Date dueDate = dateFormat.parse(dueDateStr);

            PropertyFee fee = new PropertyFee();
            fee.setUserId(userId);
            fee.setFeeType(feeType);
            fee.setAmount(amount);
            fee.setPeriod(period);
            fee.setDueDate(dueDate);
            fee.setStatus("unpaid");

            if (feeDao.insert(fee)) {
                out.print(JsonResponse.success("费用创建成功").toJson());
            } else {
                out.print(JsonResponse.error("创建失败").toJson());
            }
        } catch (ParseException e) {
            out.print(JsonResponse.error("日期格式错误").toJson());
        }
    }

    private void handlePay(HttpServletRequest req, PrintWriter out) throws IOException {
        JsonObject json = gson.fromJson(getRequestBody(req), JsonObject.class);
        Integer id = json.get("id").getAsInt();
        String paymentMethod = json.get("paymentMethod").getAsString();

        if (feeDao.pay(id, paymentMethod)) {
            out.print(JsonResponse.success("支付成功").toJson());
        } else {
            out.print(JsonResponse.error("支付失败").toJson());
        }
    }

    private void handleDelete(HttpServletRequest req, PrintWriter out, String pathInfo) {
        Integer id = Integer.parseInt(pathInfo.substring(1));

        if (feeDao.delete(id)) {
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
