package com.community.dao;

import com.community.model.Visitor;
import com.community.util.DBUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * 访客数据访问对象
 */
public class VisitorDao {

    public List<Visitor> findByUserId(Integer userId) {
        List<Visitor> visitors = new ArrayList<>();
        String sql = "SELECT v.*, u.real_name as user_name, u.phone as user_phone " +
                     "FROM visitors v " +
                     "LEFT JOIN users u ON v.user_id = u.id " +
                     "WHERE v.user_id = ? " +
                     "ORDER BY v.visit_date DESC";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                visitors.add(mapResultSetToVisitor(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return visitors;
    }

    public List<Visitor> findAll() {
        List<Visitor> visitors = new ArrayList<>();
        String sql = "SELECT v.*, u.real_name as user_name, u.phone as user_phone " +
                     "FROM visitors v " +
                     "LEFT JOIN users u ON v.user_id = u.id " +
                     "ORDER BY v.visit_date DESC";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                visitors.add(mapResultSetToVisitor(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return visitors;
    }

    public List<Visitor> findByStatus(String status) {
        List<Visitor> visitors = new ArrayList<>();
        String sql = "SELECT v.*, u.real_name as user_name, u.phone as user_phone " +
                     "FROM visitors v " +
                     "LEFT JOIN users u ON v.user_id = u.id " +
                     "WHERE v.status = ? " +
                     "ORDER BY v.visit_date DESC";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, status);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                visitors.add(mapResultSetToVisitor(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return visitors;
    }

    public Visitor findById(Integer id) {
        String sql = "SELECT v.*, u.real_name as user_name, u.phone as user_phone " +
                     "FROM visitors v " +
                     "LEFT JOIN users u ON v.user_id = u.id " +
                     "WHERE v.id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return mapResultSetToVisitor(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean insert(Visitor visitor) {
        String sql = "INSERT INTO visitors (user_id, visitor_name, visitor_phone, visitor_id_card, visit_reason, visit_date, status) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setInt(1, visitor.getUserId());
            pstmt.setString(2, visitor.getVisitorName());
            pstmt.setString(3, visitor.getVisitorPhone());
            pstmt.setString(4, visitor.getVisitorIdCard());
            pstmt.setString(5, visitor.getVisitReason());
            pstmt.setTimestamp(6, visitor.getVisitDate());
            pstmt.setString(7, visitor.getStatus());

            int rows = pstmt.executeUpdate();
            if (rows > 0) {
                ResultSet rs = pstmt.getGeneratedKeys();
                if (rs.next()) {
                    visitor.setId(rs.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean updateStatus(Integer id, String status) {
        String sql = "UPDATE visitors SET status = ? WHERE id = ?";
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

    public boolean setLeaveDate(Integer id, Timestamp leaveDate) {
        String sql = "UPDATE visitors SET leave_date = ?, status = 'completed' WHERE id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setTimestamp(1, leaveDate);
            pstmt.setInt(2, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean delete(Integer id) {
        String sql = "DELETE FROM visitors WHERE id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    private Visitor mapResultSetToVisitor(ResultSet rs) throws SQLException {
        Visitor visitor = new Visitor();
        visitor.setId(rs.getInt("id"));
        visitor.setUserId(rs.getInt("user_id"));
        visitor.setVisitorName(rs.getString("visitor_name"));
        visitor.setVisitorPhone(rs.getString("visitor_phone"));
        visitor.setVisitorIdCard(rs.getString("visitor_id_card"));
        visitor.setVisitReason(rs.getString("visit_reason"));
        visitor.setVisitDate(rs.getTimestamp("visit_date"));
        visitor.setLeaveDate(rs.getTimestamp("leave_date"));
        visitor.setStatus(rs.getString("status"));
        visitor.setCreatedAt(rs.getTimestamp("created_at"));
        visitor.setUserName(rs.getString("user_name"));
        visitor.setUserPhone(rs.getString("user_phone"));
        return visitor;
    }
}
