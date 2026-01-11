package com.community.filter;

import com.community.util.JWTUtil;
import com.community.util.JsonResponse;

import javax.servlet.*;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;

/**
 * JWT认证过滤器
 */
@WebFilter(filterName = "AuthFilter", urlPatterns = {"/api/*"})
public class AuthFilter implements Filter {

    private static final String[] EXCLUDE_PATHS = {
            "/api/user/login",
            "/api/user/register"
    };

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        // 设置响应编码
        resp.setContentType("application/json;charset=UTF-8");
        resp.setCharacterEncoding("UTF-8");

        // 允许跨域
        resp.setHeader("Access-Control-Allow-Origin", "*");
        resp.setHeader("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
        resp.setHeader("Access-Control-Allow-Headers", "Content-Type, Authorization");

        // OPTIONS请求直接放行
        if ("OPTIONS".equals(req.getMethod())) {
            resp.setStatus(HttpServletResponse.SC_OK);
            return;
        }

        String path = req.getRequestURI();

        // 检查是否是排除路径
        for (String excludePath : EXCLUDE_PATHS) {
            if (path.endsWith(excludePath)) {
                chain.doFilter(request, response);
                return;
            }
        }

        // 获取Token
        String token = req.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }

        // 验证Token
        if (token == null || !JWTUtil.validateToken(token)) {
            PrintWriter out = resp.getWriter();
            out.print(JsonResponse.error(401, "未授权，请先登录").toJson());
            out.flush();
            return;
        }

        // 将用户信息存入request
        Integer userId = JWTUtil.getUserId(token);
        String username = JWTUtil.getUsername(token);
        String role = JWTUtil.getRole(token);

        req.setAttribute("userId", userId);
        req.setAttribute("username", username);
        req.setAttribute("role", role);

        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {
    }
}
