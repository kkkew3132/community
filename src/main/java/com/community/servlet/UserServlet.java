package com.community.servlet;

import com.community.dao.UserDao;
import com.community.model.User;
import com.community.util.JWTUtil;
import com.community.util.JsonResponse;
import com.community.util.MD5Util;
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
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 用户Servlet
 */
@WebServlet(name = "UserServlet", urlPatterns = {"/api/user/*"})
public class UserServlet extends HttpServlet {
    private UserDao userDao = new UserDao();
    private Gson gson = new Gson();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setContentType("application/json;charset=UTF-8");

        String pathInfo = req.getPathInfo();
        PrintWriter out = resp.getWriter();

        if ("/login".equals(pathInfo)) {
            handleLogin(req, out);
        } else if ("/register".equals(pathInfo)) {
            handleRegister(req, out);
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

        if ("/profile".equals(pathInfo)) {
            handleGetProfile(req, out);
        } else if ("/service-list".equals(pathInfo)) {
            handleGetServiceList(req, out);
        } else if ("/residents".equals(pathInfo)) {
            handleGetResidents(req, out);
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

        if ("/profile".equals(pathInfo)) {
            handleUpdateProfile(req, out);
        } else if ("/password".equals(pathInfo)) {
            handleChangePassword(req, out);
        } else {
            out.print(JsonResponse.error("未知的请求路径").toJson());
        }
        out.flush();
    }

    private void handleLogin(HttpServletRequest req, PrintWriter out) throws IOException {
        JsonObject json = gson.fromJson(getRequestBody(req), JsonObject.class);
        String username = json.get("username").getAsString();
        String password = json.get("password").getAsString();

        User user = userDao.findByUsername(username);
        if (user == null) {
            out.print(JsonResponse.error("用户不存在").toJson());
            return;
        }

        if (!MD5Util.verify(password, user.getPassword())) {
            out.print(JsonResponse.error("密码错误").toJson());
            return;
        }

        if (!user.getStatus()) {
            out.print(JsonResponse.error("账号已被禁用").toJson());
            return;
        }

        String token = JWTUtil.generateToken(user.getId(), user.getUsername(), user.getRole());

        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        data.put("user", getUserInfo(user));

        out.print(JsonResponse.success("登录成功", data).toJson());
    }

    private void handleRegister(HttpServletRequest req, PrintWriter out) throws IOException {
        JsonObject json = gson.fromJson(getRequestBody(req), JsonObject.class);
        String username = json.get("username").getAsString();
        String password = json.get("password").getAsString();
        String realName = json.get("realName").getAsString();
        String phone = json.get("phone").getAsString();
        String email = json.get("email").getAsString();
        String role = json.has("role") ? json.get("role").getAsString() : "resident";

        if (userDao.findByUsername(username) != null) {
            out.print(JsonResponse.error("用户名已存在").toJson());
            return;
        }

        User user = new User();
        user.setUsername(username);
        user.setPassword(MD5Util.encrypt(password));
        user.setRealName(realName);
        user.setPhone(phone);
        user.setEmail(email);
        user.setRole(role);

        if (userDao.insert(user)) {
            out.print(JsonResponse.success("注册成功", getUserInfo(user)));
        } else {
            out.print(JsonResponse.error("注册失败").toJson());
        }
    }

    private void handleGetProfile(HttpServletRequest req, PrintWriter out) {
        Integer userId = (Integer) req.getAttribute("userId");
        User user = userDao.findById(userId);

        if (user != null) {
            out.print(JsonResponse.success(getUserInfo(user)).toJson());
        } else {
            out.print(JsonResponse.error("用户不存在").toJson());
        }
    }

    private void handleUpdateProfile(HttpServletRequest req, PrintWriter out) throws IOException {
        Integer userId = (Integer) req.getAttribute("userId");
        JsonObject json = gson.fromJson(getRequestBody(req), JsonObject.class);

        User user = userDao.findById(userId);
        if (user == null) {
            out.print(JsonResponse.error("用户不存在").toJson());
            return;
        }

        if (json.has("realName")) user.setRealName(json.get("realName").getAsString());
        if (json.has("phone")) user.setPhone(json.get("phone").getAsString());
        if (json.has("email")) user.setEmail(json.get("email").getAsString());
        if (json.has("avatar")) user.setAvatar(json.get("avatar").getAsString());
        if (json.has("idCard")) user.setIdCard(json.get("idCard").getAsString());

        if (userDao.update(user)) {
            out.print(JsonResponse.success("更新成功", getUserInfo(user)).toJson());
        } else {
            out.print(JsonResponse.error("更新失败").toJson());
        }
    }

    private void handleGetServiceList(HttpServletRequest req, PrintWriter out) {
        List<User> serviceUsers = userDao.findByRole("service");
        List<Map<String, Object>> result = new ArrayList<>();
        
        for (User user : serviceUsers) {
            result.add(getUserInfo(user));
        }
        
        out.print(JsonResponse.success(result).toJson());
    }

    private void handleGetResidents(HttpServletRequest req, PrintWriter out) {
        List<User> residents = userDao.findByRole("resident");
        List<Map<String, Object>> result = new ArrayList<>();
        
        for (User user : residents) {
            result.add(getUserInfo(user));
        }
        
        out.print(JsonResponse.success(result).toJson());
    }

    private void handleChangePassword(HttpServletRequest req, PrintWriter out) throws IOException {
        Integer userId = (Integer) req.getAttribute("userId");
        JsonObject json = gson.fromJson(getRequestBody(req), JsonObject.class);

        if (!json.has("oldPassword") || !json.has("newPassword")) {
            out.print(JsonResponse.error("参数不完整").toJson());
            return;
        }

        String oldPassword = json.get("oldPassword").getAsString();
        String newPassword = json.get("newPassword").getAsString();

        // 验证新密码长度
        if (newPassword.length() < 6) {
            out.print(JsonResponse.error("新密码长度至少6位").toJson());
            return;
        }

        User user = userDao.findById(userId);
        if (user == null) {
            out.print(JsonResponse.error("用户不存在").toJson());
            return;
        }

        // 验证旧密码
        if (!MD5Util.verify(oldPassword, user.getPassword())) {
            out.print(JsonResponse.error("当前密码错误").toJson());
            return;
        }

        // 更新密码
        String encryptedPassword = MD5Util.encrypt(newPassword);
        if (userDao.updatePassword(userId, encryptedPassword)) {
            out.print(JsonResponse.success("密码修改成功").toJson());
        } else {
            out.print(JsonResponse.error("密码修改失败").toJson());
        }
    }

    private Map<String, Object> getUserInfo(User user) {
        Map<String, Object> info = new HashMap<>();
        info.put("id", user.getId());
        info.put("username", user.getUsername());
        info.put("realName", user.getRealName());
        info.put("phone", user.getPhone());
        info.put("email", user.getEmail());
        info.put("avatar", user.getAvatar());
        info.put("role", user.getRole());
        info.put("verified", user.getVerified());
        return info;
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
