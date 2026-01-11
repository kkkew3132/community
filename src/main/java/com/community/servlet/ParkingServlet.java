package com.community.servlet;

import com.community.dao.ParkingSpaceDao;
import com.community.model.ParkingSpace;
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
 * 停车位Servlet
 */
@WebServlet(name = "ParkingServlet", urlPatterns = {"/api/parking/*"})
public class ParkingServlet extends HttpServlet {
    private ParkingSpaceDao parkingDao = new ParkingSpaceDao();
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
        } else if ("/my".equals(pathInfo)) {
            handleMySpaces(req, out);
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
        } else if ("/rent".equals(pathInfo)) {
            handleRent(req, out);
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

        if ("/release".equals(pathInfo)) {
            handleRelease(req, out);
        } else if ("/update-fee".equals(pathInfo)) {
            handleUpdateFee(req, out);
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
        String status = req.getParameter("status");

        List<ParkingSpace> spaces;
        if (status != null && !status.isEmpty()) {
            spaces = parkingDao.findByStatus(status);
        } else {
            spaces = parkingDao.findAll();
        }

        out.print(JsonResponse.success(spaces).toJson());
    }

    private void handleAllList(HttpServletRequest req, PrintWriter out) {
        String status = req.getParameter("status");

        List<ParkingSpace> spaces;
        if (status != null && !status.isEmpty()) {
            spaces = parkingDao.findByStatus(status);
        } else {
            spaces = parkingDao.findAll();
        }

        out.print(JsonResponse.success(spaces).toJson());
    }

    private void handleMySpaces(HttpServletRequest req, PrintWriter out) {
        Integer userId = (Integer) req.getAttribute("userId");
        List<ParkingSpace> spaces = parkingDao.findByUserId(userId);
        out.print(JsonResponse.success(spaces).toJson());
    }

    private void handleDetail(HttpServletRequest req, PrintWriter out) {
        String idStr = req.getParameter("id");
        if (idStr == null || idStr.isEmpty()) {
            out.print(JsonResponse.error("缺少参数id").toJson());
            return;
        }

        Integer id = Integer.parseInt(idStr);
        ParkingSpace space = parkingDao.findById(id);

        if (space != null) {
            out.print(JsonResponse.success(space).toJson());
        } else {
            out.print(JsonResponse.error("停车位不存在").toJson());
        }
    }

    private void handleCreate(HttpServletRequest req, PrintWriter out) throws IOException {
        JsonObject json = gson.fromJson(getRequestBody(req), JsonObject.class);

        String spaceNumber = json.get("spaceNumber").getAsString();
        BigDecimal monthlyFee = json.get("monthlyFee").getAsBigDecimal();

        // 检查车位号是否已存在
        if (parkingDao.findBySpaceNumber(spaceNumber) != null) {
            out.print(JsonResponse.error("车位号已存在").toJson());
            return;
        }

        ParkingSpace space = new ParkingSpace();
        space.setSpaceNumber(spaceNumber);
        space.setMonthlyFee(monthlyFee);
        space.setStatus("available");

        if (parkingDao.insert(space)) {
            out.print(JsonResponse.success("车位创建成功").toJson());
        } else {
            out.print(JsonResponse.error("创建失败").toJson());
        }
    }

    private void handleRent(HttpServletRequest req, PrintWriter out) throws IOException {
        Integer userId = (Integer) req.getAttribute("userId");
        JsonObject json = gson.fromJson(getRequestBody(req), JsonObject.class);

        Integer id = json.get("id").getAsInt();
        String carNumber = json.get("carNumber").getAsString();
        String startDateStr = json.get("startDate").getAsString();
        String endDateStr = json.get("endDate").getAsString();

        try {
            Date startDate = dateFormat.parse(startDateStr);
            Date endDate = dateFormat.parse(endDateStr);

            // 检查车位是否可用
            ParkingSpace space = parkingDao.findById(id);
            if (space == null) {
                out.print(JsonResponse.error("车位不存在").toJson());
                return;
            }

            if (!"available".equals(space.getStatus())) {
                out.print(JsonResponse.error("车位已被占用").toJson());
                return;
            }

            if (parkingDao.rent(id, userId, carNumber, startDate, endDate)) {
                out.print(JsonResponse.success("租用成功").toJson());
            } else {
                out.print(JsonResponse.error("租用失败").toJson());
            }
        } catch (ParseException e) {
            out.print(JsonResponse.error("日期格式错误").toJson());
        }
    }

    private void handleRelease(HttpServletRequest req, PrintWriter out) throws IOException {
        JsonObject json = gson.fromJson(getRequestBody(req), JsonObject.class);
        Integer id = json.get("id").getAsInt();

        if (parkingDao.release(id)) {
            out.print(JsonResponse.success("释放成功").toJson());
        } else {
            out.print(JsonResponse.error("释放失败").toJson());
        }
    }

    private void handleUpdateFee(HttpServletRequest req, PrintWriter out) throws IOException {
        JsonObject json = gson.fromJson(getRequestBody(req), JsonObject.class);
        Integer id = json.get("id").getAsInt();
        BigDecimal monthlyFee = json.get("monthlyFee").getAsBigDecimal();

        if (parkingDao.updateFee(id, monthlyFee)) {
            out.print(JsonResponse.success("更新成功").toJson());
        } else {
            out.print(JsonResponse.error("更新失败").toJson());
        }
    }

    private void handleDelete(HttpServletRequest req, PrintWriter out, String pathInfo) {
        Integer id = Integer.parseInt(pathInfo.substring(1));

        // 检查车位是否被占用
        ParkingSpace space = parkingDao.findById(id);
        if (space != null && "occupied".equals(space.getStatus())) {
            out.print(JsonResponse.error("车位已被占用，无法删除").toJson());
            return;
        }

        if (parkingDao.delete(id)) {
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
