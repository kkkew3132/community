package com.community.dao;

import com.community.model.PropertyFee;
import com.community.util.DBUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * 物业费用数据访问对象
 */
public class PropertyFeeDao {

    public List<PropertyFee> findByUserId(Integer userId) {
        List<PropertyFee> fees = new ArrayList<>();
        String sql = "SELECT pf.*, u.real_name as user_name, u.phone as user_phone " +
                     "FROM property_fees pf " +
                     "LEFT JOIN users u ON pf.user_id = u.id " +
                     "WHERE pf.user_id = ? " +
                     "ORDER BY pf.created_at DESC";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                fees.add(mapResultSetToPropertyFee(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return fees;
    }

    public List<PropertyFee> findAll() {
        List<PropertyFee> fees = new ArrayList<>();
        String sql = "SELECT pf.*, u.real_name as user_name, u.phone as user_phone " +
                     "FROM property_fees pf " +
                     "LEFT JOIN users u ON pf.user_id = u.id " +
                     "ORDER BY pf.created_at DESC";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                fees.add(mapResultSetToPropertyFee(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return fees;
    }

    public List<PropertyFee> findByStatus(String status) {
        List<PropertyFee> fees = new ArrayList<>();
        String sql = "SELECT pf.*, u.real_name as user_name, u.phone as user_phone " +
                     "FROM property_fees pf " +
                     "LEFT JOIN users u ON pf.user_id = u.id " +
                     "WHERE pf.status = ? " +
                     "ORDER BY pf.created_at DESC";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, status);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                fees.add(mapResultSetToPropertyFee(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return fees;
    }

    public PropertyFee findById(Integer id) {
        String sql = "SELECT pf.*, u.real_name as user_name, u.phone as user_phone " +
                     "FROM property_fees pf " +
                     "LEFT JOIN users u ON pf.user_id = u.id " +
                     "WHERE pf.id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return mapResultSetToPropertyFee(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean insert(PropertyFee fee) {
        String sql = "INSERT INTO property_fees (user_id, fee_type, amount, period, due_date, status) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setInt(1, fee.getUserId());
            pstmt.setString(2, fee.getFeeType());
            pstmt.setBigDecimal(3, fee.getAmount());
            pstmt.setString(4, fee.getPeriod());
            pstmt.setDate(5, new java.sql.Date(fee.getDueDate().getTime()));
            pstmt.setString(6, fee.getStatus());

            int rows = pstmt.executeUpdate();
            if (rows > 0) {
                ResultSet rs = pstmt.getGeneratedKeys();
                if (rs.next()) {
                    fee.setId(rs.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean pay(Integer id, String paymentMethod) {
        String sql = "UPDATE property_fees SET status = 'paid', paid_at = CURRENT_TIMESTAMP, payment_method = ? WHERE id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, paymentMethod);
            pstmt.setInt(2, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean delete(Integer id) {
        String sql = "DELETE FROM property_fees WHERE id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    private PropertyFee mapResultSetToPropertyFee(ResultSet rs) throws SQLException {
        PropertyFee fee = new PropertyFee();
        fee.setId(rs.getInt("id"));
        fee.setUserId(rs.getInt("user_id"));
        fee.setFeeType(rs.getString("fee_type"));
        fee.setAmount(rs.getBigDecimal("amount"));
        fee.setPeriod(rs.getString("period"));
        fee.setDueDate(rs.getDate("due_date"));
        fee.setStatus(rs.getString("status"));
        fee.setPaidAt(rs.getTimestamp("paid_at"));
        fee.setPaymentMethod(rs.getString("payment_method"));
        fee.setCreatedAt(rs.getTimestamp("created_at"));
        fee.setUserName(rs.getString("user_name"));
        fee.setUserPhone(rs.getString("user_phone"));
        return fee;
    }
}
