package com.community.dao;

import com.community.model.Repair;
import com.community.util.DBUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * 报修数据访问对象
 */
public class RepairDao {

    public boolean insert(Repair repair) {
        String sql = "INSERT INTO repairs (user_id, title, description, images, category, location, status) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setInt(1, repair.getUserId());
            pstmt.setString(2, repair.getTitle());
            pstmt.setString(3, repair.getDescription());
            pstmt.setString(4, repair.getImages());
            pstmt.setString(5, repair.getCategory());
            pstmt.setString(6, repair.getLocation());
            pstmt.setString(7, repair.getStatus());

            int rows = pstmt.executeUpdate();
            if (rows > 0) {
                ResultSet rs = pstmt.getGeneratedKeys();
                if (rs.next()) {
                    repair.setId(rs.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public List<Repair> findByUserId(Integer userId) {
        List<Repair> repairs = new ArrayList<>();
        String sql = "SELECT r.*, u.real_name as user_name, h.real_name as handler_name " +
                     "FROM repairs r " +
                     "LEFT JOIN users u ON r.user_id = u.id " +
                     "LEFT JOIN users h ON r.handler_id = h.id " +
                     "WHERE r.user_id = ? " +
                     "ORDER BY r.created_at DESC";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                repairs.add(mapResultSetToRepair(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return repairs;
    }

    public List<Repair> findAll() {
        List<Repair> repairs = new ArrayList<>();
        String sql = "SELECT r.*, u.real_name as user_name, h.real_name as handler_name " +
                     "FROM repairs r " +
                     "LEFT JOIN users u ON r.user_id = u.id " +
                     "LEFT JOIN users h ON r.handler_id = h.id " +
                     "ORDER BY r.created_at DESC";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                repairs.add(mapResultSetToRepair(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return repairs;
    }

    public List<Repair> findByStatus(String status) {
        List<Repair> repairs = new ArrayList<>();
        String sql = "SELECT r.*, u.real_name as user_name, h.real_name as handler_name " +
                     "FROM repairs r " +
                     "LEFT JOIN users u ON r.user_id = u.id " +
                     "LEFT JOIN users h ON r.handler_id = h.id " +
                     "WHERE r.status = ? " +
                     "ORDER BY r.created_at DESC";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, status);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                repairs.add(mapResultSetToRepair(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return repairs;
    }

    public Repair findById(Integer id) {
        String sql = "SELECT r.*, u.real_name as user_name, h.real_name as handler_name " +
                     "FROM repairs r " +
                     "LEFT JOIN users u ON r.user_id = u.id " +
                     "LEFT JOIN users h ON r.handler_id = h.id " +
                     "WHERE r.id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return mapResultSetToRepair(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean updateStatus(Integer id, String status) {
        String sql = "UPDATE repairs SET status = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, status);
            pstmt.setInt(2, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean assignHandler(Integer id, Integer handlerId) {
        String sql = "UPDATE repairs SET handler_id = ?, status = 'processing', updated_at = CURRENT_TIMESTAMP WHERE id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, handlerId);
            pstmt.setInt(2, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public List<Repair> findByHandlerId(Integer handlerId) {
        List<Repair> repairs = new ArrayList<>();
        String sql = "SELECT r.*, u.real_name as user_name, h.real_name as handler_name " +
                     "FROM repairs r " +
                     "LEFT JOIN users u ON r.user_id = u.id " +
                     "LEFT JOIN users h ON r.handler_id = h.id " +
                     "WHERE r.handler_id = ? " +
                     "ORDER BY r.created_at DESC";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, handlerId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                repairs.add(mapResultSetToRepair(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return repairs;
    }

    public boolean addRating(Integer id, Integer rating, String comment) {
        String sql = "UPDATE repairs SET rating = ?, comment = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, rating);
            pstmt.setString(2, comment);
            pstmt.setInt(3, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    private Repair mapResultSetToRepair(ResultSet rs) throws SQLException {
        Repair repair = new Repair();
        repair.setId(rs.getInt("id"));
        repair.setUserId(rs.getInt("user_id"));
        repair.setTitle(rs.getString("title"));
        repair.setDescription(rs.getString("description"));
        repair.setImages(rs.getString("images"));
        repair.setCategory(rs.getString("category"));
        repair.setLocation(rs.getString("location"));
        repair.setStatus(rs.getString("status"));
        repair.setHandlerId(rs.getInt("handler_id"));
        repair.setRating(rs.getInt("rating"));
        repair.setComment(rs.getString("comment"));
        repair.setCreatedAt(rs.getTimestamp("created_at"));
        repair.setUpdatedAt(rs.getTimestamp("updated_at"));
        repair.setCompletedAt(rs.getTimestamp("completed_at"));
        repair.setUserName(rs.getString("user_name"));
        repair.setHandlerName(rs.getString("handler_name"));
        return repair;
    }
}
