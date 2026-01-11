package com.community.dao;

import com.community.model.CommunityPost;
import com.community.util.DBUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * 邻里圈动态数据访问对象
 */
public class CommunityPostDao {

    public boolean insert(CommunityPost post) {
        String sql = "INSERT INTO community_posts (user_id, content, images, status) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setInt(1, post.getUserId());
            pstmt.setString(2, post.getContent());
            pstmt.setString(3, post.getImages());
            pstmt.setInt(4, post.getStatus());

            int rows = pstmt.executeUpdate();
            if (rows > 0) {
                ResultSet rs = pstmt.getGeneratedKeys();
                if (rs.next()) {
                    post.setId(rs.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public List<CommunityPost> findAll() {
        List<CommunityPost> posts = new ArrayList<>();
        String sql = "SELECT p.*, u.real_name as user_name, u.avatar as user_avatar " +
                     "FROM community_posts p " +
                     "LEFT JOIN users u ON p.user_id = u.id " +
                     "WHERE p.status = 1 " +
                     "ORDER BY p.created_at DESC";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                posts.add(mapResultSetToPost(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return posts;
    }

    public List<CommunityPost> findByUserId(Integer userId) {
        List<CommunityPost> posts = new ArrayList<>();
        String sql = "SELECT p.*, u.real_name as user_name, u.avatar as user_avatar " +
                     "FROM community_posts p " +
                     "LEFT JOIN users u ON p.user_id = u.id " +
                     "WHERE p.user_id = ? AND p.status = 1 " +
                     "ORDER BY p.created_at DESC";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                posts.add(mapResultSetToPost(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return posts;
    }

    public CommunityPost findById(Integer id) {
        String sql = "SELECT p.*, u.real_name as user_name, u.avatar as user_avatar " +
                     "FROM community_posts p " +
                     "LEFT JOIN users u ON p.user_id = u.id " +
                     "WHERE p.id = ? AND p.status = 1";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return mapResultSetToPost(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean delete(Integer id) {
        String sql = "UPDATE community_posts SET status = 0 WHERE id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean addLike(Integer id) {
        String sql = "UPDATE community_posts SET likes = likes + 1 WHERE id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean incrementCommentCount(Integer id) {
        String sql = "UPDATE community_posts SET comments_count = comments_count + 1 WHERE id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    private CommunityPost mapResultSetToPost(ResultSet rs) throws SQLException {
        CommunityPost post = new CommunityPost();
        post.setId(rs.getInt("id"));
        post.setUserId(rs.getInt("user_id"));
        post.setContent(rs.getString("content"));
        post.setImages(rs.getString("images"));
        post.setLikes(rs.getInt("likes"));
        post.setCommentsCount(rs.getInt("comments_count"));
        post.setStatus(rs.getInt("status"));
        post.setCreatedAt(rs.getTimestamp("created_at"));
        post.setUpdatedAt(rs.getTimestamp("updated_at"));
        post.setUserName(rs.getString("user_name"));
        post.setUserAvatar(rs.getString("user_avatar"));
        return post;
    }
}
