package com.community.servlet;

import com.community.dao.CommentDao;
import com.community.dao.CommunityPostDao;
import com.community.model.Comment;
import com.community.model.CommunityPost;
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
 * 邻里圈Servlet
 */
@WebServlet(name = "CommunityPostServlet", urlPatterns = {"/api/community/*"})
public class CommunityPostServlet extends HttpServlet {
    private CommunityPostDao postDao = new CommunityPostDao();
    private CommentDao commentDao = new CommentDao();
    private Gson gson = new Gson();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setContentType("application/json;charset=UTF-8");

        String pathInfo = req.getPathInfo();
        PrintWriter out = resp.getWriter();

        if ("/publish".equals(pathInfo)) {
            handlePublish(req, out);
        } else if ("/comment".equals(pathInfo)) {
            handleAddComment(req, out);
        } else if ("/like".equals(pathInfo)) {
            handleLike(req, out);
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
        } else if ("/my-posts".equals(pathInfo)) {
            handleMyPosts(req, out);
        } else if ("/detail".equals(pathInfo)) {
            handleDetail(req, out);
        } else if ("/comments".equals(pathInfo)) {
            handleGetComments(req, out);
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

        if ("/post".equals(pathInfo)) {
            handleDeletePost(req, out);
        } else if ("/comment".equals(pathInfo)) {
            handleDeleteComment(req, out);
        } else {
            out.print(JsonResponse.error("未知的请求路径").toJson());
        }
        out.flush();
    }

    private void handlePublish(HttpServletRequest req, PrintWriter out) throws IOException {
        Integer userId = (Integer) req.getAttribute("userId");
        JsonObject json = gson.fromJson(getRequestBody(req), JsonObject.class);

        String content = json.get("content").getAsString();
        String images = json.has("images") ? json.get("images").getAsString() : "";

        CommunityPost post = new CommunityPost();
        post.setUserId(userId);
        post.setContent(content);
        post.setImages(images);
        post.setStatus(1);

        if (postDao.insert(post)) {
            Map<String, Object> data = new HashMap<>();
            data.put("id", post.getId());
            out.print(JsonResponse.success("发布成功", data).toJson());
        } else {
            out.print(JsonResponse.error("发布失败").toJson());
        }
    }

    private void handleList(HttpServletRequest req, PrintWriter out) {
        List<CommunityPost> posts = postDao.findAll();
        out.print(JsonResponse.success(posts).toJson());
    }

    private void handleMyPosts(HttpServletRequest req, PrintWriter out) {
        Integer userId = (Integer) req.getAttribute("userId");
        List<CommunityPost> posts = postDao.findByUserId(userId);
        out.print(JsonResponse.success(posts).toJson());
    }

    private void handleDetail(HttpServletRequest req, PrintWriter out) {
        String idStr = req.getParameter("id");
        if (idStr == null || idStr.isEmpty()) {
            out.print(JsonResponse.error("缺少参数id").toJson());
            return;
        }

        Integer id = Integer.parseInt(idStr);
        CommunityPost post = postDao.findById(id);

        if (post != null) {
            out.print(JsonResponse.success(post).toJson());
        } else {
            out.print(JsonResponse.error("动态不存在").toJson());
        }
    }

    private void handleAddComment(HttpServletRequest req, PrintWriter out) throws IOException {
        Integer userId = (Integer) req.getAttribute("userId");
        JsonObject json = gson.fromJson(getRequestBody(req), JsonObject.class);

        Integer postId = json.get("postId").getAsInt();
        String content = json.get("content").getAsString();
        Integer parentId = json.has("parentId") ? json.get("parentId").getAsInt() : null;

        Comment comment = new Comment();
        comment.setPostId(postId);
        comment.setUserId(userId);
        comment.setContent(content);
        comment.setParentId(parentId);

        if (commentDao.insert(comment)) {
            // 更新动态的评论数
            postDao.incrementCommentCount(postId);
            Map<String, Object> data = new HashMap<>();
            data.put("id", comment.getId());
            out.print(JsonResponse.success("评论成功", data).toJson());
        } else {
            out.print(JsonResponse.error("评论失败").toJson());
        }
    }

    private void handleGetComments(HttpServletRequest req, PrintWriter out) {
        String postIdStr = req.getParameter("postId");
        if (postIdStr == null || postIdStr.isEmpty()) {
            out.print(JsonResponse.error("缺少参数postId").toJson());
            return;
        }

        Integer postId = Integer.parseInt(postIdStr);
        List<Comment> comments = commentDao.findByPostId(postId);
        out.print(JsonResponse.success(comments).toJson());
    }

    private void handleLike(HttpServletRequest req, PrintWriter out) throws IOException {
        JsonObject json = gson.fromJson(getRequestBody(req), JsonObject.class);
        Integer postId = json.get("postId").getAsInt();

        if (postDao.addLike(postId)) {
            out.print(JsonResponse.success("点赞成功").toJson());
        } else {
            out.print(JsonResponse.error("点赞失败").toJson());
        }
    }

    private void handleDeletePost(HttpServletRequest req, PrintWriter out) {
        String idStr = req.getParameter("id");
        if (idStr == null || idStr.isEmpty()) {
            out.print(JsonResponse.error("缺少参数id").toJson());
            return;
        }

        Integer id = Integer.parseInt(idStr);
        if (postDao.delete(id)) {
            out.print(JsonResponse.success("删除成功").toJson());
        } else {
            out.print(JsonResponse.error("删除失败").toJson());
        }
    }

    private void handleDeleteComment(HttpServletRequest req, PrintWriter out) {
        String idStr = req.getParameter("id");
        if (idStr == null || idStr.isEmpty()) {
            out.print(JsonResponse.error("缺少参数id").toJson());
            return;
        }

        Integer id = Integer.parseInt(idStr);
        if (commentDao.delete(id)) {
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
