package com.community.dao;

import com.community.model.ParkingSpace;
import com.community.util.DBUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * 停车位数据访问对象
 */
public class ParkingSpaceDao {

    public List<ParkingSpace> findAll() {
        List<ParkingSpace> spaces = new ArrayList<>();
        String sql = "SELECT ps.*, u.real_name as user_name, u.phone as user_phone " +
                     "FROM parking_spaces ps " +
                     "LEFT JOIN users u ON ps.user_id = u.id " +
                     "ORDER BY ps.space_number";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                spaces.add(mapResultSetToParkingSpace(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return spaces;
    }

    public List<ParkingSpace> findByStatus(String status) {
        List<ParkingSpace> spaces = new ArrayList<>();
        String sql = "SELECT ps.*, u.real_name as user_name, u.phone as user_phone " +
                     "FROM parking_spaces ps " +
                     "LEFT JOIN users u ON ps.user_id = u.id " +
                     "WHERE ps.status = ? " +
                     "ORDER BY ps.space_number";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, status);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                spaces.add(mapResultSetToParkingSpace(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return spaces;
    }

    public List<ParkingSpace> findByUserId(Integer userId) {
        List<ParkingSpace> spaces = new ArrayList<>();
        String sql = "SELECT ps.*, u.real_name as user_name, u.phone as user_phone " +
                     "FROM parking_spaces ps " +
                     "LEFT JOIN users u ON ps.user_id = u.id " +
                     "WHERE ps.user_id = ? " +
                     "ORDER BY ps.space_number";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                spaces.add(mapResultSetToParkingSpace(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return spaces;
    }

    public ParkingSpace findById(Integer id) {
        String sql = "SELECT ps.*, u.real_name as user_name, u.phone as user_phone " +
                     "FROM parking_spaces ps " +
                     "LEFT JOIN users u ON ps.user_id = u.id " +
                     "WHERE ps.id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return mapResultSetToParkingSpace(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public ParkingSpace findBySpaceNumber(String spaceNumber) {
        String sql = "SELECT ps.*, u.real_name as user_name, u.phone as user_phone " +
                     "FROM parking_spaces ps " +
                     "LEFT JOIN users u ON ps.user_id = u.id " +
                     "WHERE ps.space_number = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, spaceNumber);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return mapResultSetToParkingSpace(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean insert(ParkingSpace space) {
        String sql = "INSERT INTO parking_spaces (space_number, status, monthly_fee) VALUES (?, ?, ?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, space.getSpaceNumber());
            pstmt.setString(2, space.getStatus());
            pstmt.setBigDecimal(3, space.getMonthlyFee());

            int rows = pstmt.executeUpdate();
            if (rows > 0) {
                ResultSet rs = pstmt.getGeneratedKeys();
                if (rs.next()) {
                    space.setId(rs.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean rent(Integer id, Integer userId, String carNumber, java.util.Date startDate, java.util.Date endDate) {
        String sql = "UPDATE parking_spaces SET user_id = ?, car_number = ?, status = 'occupied', " +
                     "start_date = ?, end_date = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            pstmt.setString(2, carNumber);
            pstmt.setDate(3, new java.sql.Date(startDate.getTime()));
            pstmt.setDate(4, new java.sql.Date(endDate.getTime()));
            pstmt.setInt(5, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean release(Integer id) {
        String sql = "UPDATE parking_spaces SET user_id = NULL, car_number = NULL, status = 'available', " +
                     "start_date = NULL, end_date = NULL, updated_at = CURRENT_TIMESTAMP WHERE id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean updateFee(Integer id, java.math.BigDecimal monthlyFee) {
        String sql = "UPDATE parking_spaces SET monthly_fee = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setBigDecimal(1, monthlyFee);
            pstmt.setInt(2, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean delete(Integer id) {
        String sql = "DELETE FROM parking_spaces WHERE id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    private ParkingSpace mapResultSetToParkingSpace(ResultSet rs) throws SQLException {
        ParkingSpace space = new ParkingSpace();
        space.setId(rs.getInt("id"));
        space.setSpaceNumber(rs.getString("space_number"));
        space.setUserId(rs.getInt("user_id"));
        space.setCarNumber(rs.getString("car_number"));
        space.setStatus(rs.getString("status"));
        space.setMonthlyFee(rs.getBigDecimal("monthly_fee"));
        space.setStartDate(rs.getDate("start_date"));
        space.setEndDate(rs.getDate("end_date"));
        space.setCreatedAt(rs.getTimestamp("created_at"));
        space.setUpdatedAt(rs.getTimestamp("updated_at"));
        space.setUserName(rs.getString("user_name"));
        space.setUserPhone(rs.getString("user_phone"));
        return space;
    }
}
