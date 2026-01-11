package com.community.servlet;

import com.community.dao.ActivityDao;
import com.community.model.Activity;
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
import java.sql.Timestamp;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 活动Servlet
 */
@WebServlet(name = "ActivityServlet", urlPatterns = {"/api/activity/*"})
public class ActivityServlet extends HttpServlet {
    private ActivityDao activityDao = new ActivityDao();
    private Gson gson = new Gson();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setContentType("application/json;charset=UTF-8");

        String pathInfo = req.getPathInfo();
        PrintWriter out = resp.getWriter();

        if ("/create".equals(pathInfo)) {
            handleCreate(req, out);
        } else if ("/register".equals(pathInfo)) {
            handleRegister(req, out);
        } else if ("/cancel".equals(pathInfo)) {
            handleCancelRegistration(req, out);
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
        } else if ("/detail".equals(pathInfo)) {
            handleDetail(req, out);
        } else if ("/my-activities".equals(pathInfo)) {
            handleMyActivities(req, out);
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

        if ("/update".equals(pathInfo)) {
            handleUpdate(req, out);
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

        if ("/delete".equals(pathInfo)) {
            handleDelete(req, out);
        } else {
            out.print(JsonResponse.error("未知的请求路径").toJson());
        }
        out.flush();
    }

    private void handleCreate(HttpServletRequest req, PrintWriter out) throws IOException {
        Integer userId = (Integer) req.getAttribute("userId");
        JsonObject json = gson.fromJson(getRequestBody(req), JsonObject.class);

        Activity activity = new Activity();
        activity.setOrganizerId(userId);
        activity.setTitle(json.get("title").getAsString());
        activity.setDescription(json.get("description").getAsString());
        activity.setCoverImage(json.has("coverImage") ? json.get("coverImage").getAsString() : "");
        activity.setLocation(json.get("location").getAsString());
        activity.setStartTime(Timestamp.valueOf(json.get("startTime").getAsString()));
        activity.setEndTime(Timestamp.valueOf(json.get("endTime").getAsString()));
        activity.setMaxParticipants(json.get("maxParticipants").getAsInt());
        activity.setStatus("upcoming");

        if (activityDao.insert(activity)) {
            Map<String, Object> data = new HashMap<>();
            data.put("id", activity.getId());
            out.print(JsonResponse.success("活动创建成功", data).toJson());
        } else {
            out.print(JsonResponse.error("活动创建失败").toJson());
        }
    }

    private void handleList(HttpServletRequest req, PrintWriter out) {
        Integer userId = (Integer) req.getAttribute("userId");
        String status = req.getParameter("status");

        List<Activity> activities;
        if (status != null && !status.isEmpty()) {
            activities = activityDao.findByStatus(status, userId);
        } else {
            activities = activityDao.findAll(userId);
        }

        out.print(JsonResponse.success(activities).toJson());
    }

    private void handleDetail(HttpServletRequest req, PrintWriter out) {
        String idStr = req.getParameter("id");
        if (idStr == null || idStr.isEmpty()) {
            out.print(JsonResponse.error("缺少参数id").toJson());
            return;
        }

        Integer userId = (Integer) req.getAttribute("userId");
        Integer id = Integer.parseInt(idStr);
        Activity activity = activityDao.findById(id, userId);

        if (activity != null) {
            out.print(JsonResponse.success(activity).toJson());
        } else {
            out.print(JsonResponse.error("活动不存在").toJson());
        }
    }

    private void handleMyActivities(HttpServletRequest req, PrintWriter out) {
        Integer userId = (Integer) req.getAttribute("userId");
        List<Activity> activities = activityDao.findByOrganizerId(userId);
        out.print(JsonResponse.success(activities).toJson());
    }

    private void handleUpdate(HttpServletRequest req, PrintWriter out) throws IOException {
        Integer userId = (Integer) req.getAttribute("userId");
        JsonObject json = gson.fromJson(getRequestBody(req), JsonObject.class);

        Integer id = json.get("id").getAsInt();
        Activity activity = activityDao.findById(id, userId);

        if (activity == null) {
            out.print(JsonResponse.error("活动不存在").toJson());
            return;
        }

        if (!activity.getOrganizerId().equals(userId)) {
            out.print(JsonResponse.error("无权限修改此活动").toJson());
            return;
        }

        activity.setTitle(json.get("title").getAsString());
        activity.setDescription(json.get("description").getAsString());
        activity.setCoverImage(json.has("coverImage") ? json.get("coverImage").getAsString() : activity.getCoverImage());
        activity.setLocation(json.get("location").getAsString());
        activity.setStartTime(Timestamp.valueOf(json.get("startTime").getAsString()));
        activity.setEndTime(Timestamp.valueOf(json.get("endTime").getAsString()));
        activity.setMaxParticipants(json.get("maxParticipants").getAsInt());
        if (json.has("status")) {
            activity.setStatus(json.get("status").getAsString());
        }

        if (activityDao.update(activity)) {
            out.print(JsonResponse.success("活动更新成功").toJson());
        } else {
            out.print(JsonResponse.error("活动更新失败").toJson());
        }
    }

    private void handleDelete(HttpServletRequest req, PrintWriter out) {
        Integer userId = (Integer) req.getAttribute("userId");
        String idStr = req.getParameter("id");
        
        if (idStr == null || idStr.isEmpty()) {
            out.print(JsonResponse.error("缺少参数id").toJson());
            return;
        }

        Integer id = Integer.parseInt(idStr);
        Activity activity = activityDao.findById(id, userId);

        if (activity == null) {
            out.print(JsonResponse.error("活动不存在").toJson());
            return;
        }

        if (!activity.getOrganizerId().equals(userId)) {
            out.print(JsonResponse.error("无权限删除此活动").toJson());
            return;
        }

        if (activityDao.delete(id)) {
            out.print(JsonResponse.success("活动删除成功").toJson());
        } else {
            out.print(JsonResponse.error("活动删除失败").toJson());
        }
    }

    private void handleRegister(HttpServletRequest req, PrintWriter out) throws IOException {
        Integer userId = (Integer) req.getAttribute("userId");
        JsonObject json = gson.fromJson(getRequestBody(req), JsonObject.class);
        Integer activityId = json.get("activityId").getAsInt();

        Activity activity = activityDao.findById(activityId, userId);
        if (activity == null) {
            out.print(JsonResponse.error("活动不存在").toJson());
            return;
        }

        if (activity.getIsRegistered()) {
            out.print(JsonResponse.error("您已报名此活动").toJson());
            return;
        }

        if (activity.getCurrentParticipants() >= activity.getMaxParticipants()) {
            out.print(JsonResponse.error("活动人数已满").toJson());
            return;
        }

        if (activityDao.register(activityId, userId)) {
            out.print(JsonResponse.success("报名成功").toJson());
        } else {
            out.print(JsonResponse.error("报名失败").toJson());
        }
    }

    private void handleCancelRegistration(HttpServletRequest req, PrintWriter out) throws IOException {
        Integer userId = (Integer) req.getAttribute("userId");
        JsonObject json = gson.fromJson(getRequestBody(req), JsonObject.class);
        Integer activityId = json.get("activityId").getAsInt();

        if (activityDao.cancelRegistration(activityId, userId)) {
            out.print(JsonResponse.success("取消报名成功").toJson());
        } else {
            out.print(JsonResponse.error("取消报名失败").toJson());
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
