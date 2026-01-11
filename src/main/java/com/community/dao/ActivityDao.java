package com.community.dao;

import com.community.model.Activity;
import com.community.util.DBUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * 活动数据访问对象
 */
public class ActivityDao {

    public boolean insert(Activity activity) {
        String sql = "INSERT INTO activities (organizer_id, title, description, cover_image, location, " +
                     "start_time, end_time, max_participants, status) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setInt(1, activity.getOrganizerId());
            pstmt.setString(2, activity.getTitle());
            pstmt.setString(3, activity.getDescription());
            pstmt.setString(4, activity.getCoverImage());
            pstmt.setString(5, activity.getLocation());
            pstmt.setTimestamp(6, activity.getStartTime());
            pstmt.setTimestamp(7, activity.getEndTime());
            pstmt.setInt(8, activity.getMaxParticipants());
            pstmt.setString(9, activity.getStatus());
            int rows = pstmt.executeUpdate();

            if (rows > 0) {
                ResultSet rs = pstmt.getGeneratedKeys();
                if (rs.next()) {
                    activity.setId(rs.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public List<Activity> findAll(Integer userId) {
        List<Activity> activities = new ArrayList<>();
        String sql = "SELECT a.*, u.real_name as organizer_name, " +
                     "(SELECT COUNT(*) FROM activity_registrations ar WHERE ar.activity_id = a.id AND ar.user_id = ? AND ar.status != 'cancelled') > 0 as is_registered " +
                     "FROM activities a " +
                     "LEFT JOIN users u ON a.organizer_id = u.id " +
                     "ORDER BY a.start_time DESC";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId != null ? userId : 0);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                activities.add(mapResultSetToActivity(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return activities;
    }

    public List<Activity> findByStatus(String status, Integer userId) {
        List<Activity> activities = new ArrayList<>();
        String sql = "SELECT a.*, u.real_name as organizer_name, " +
                     "(SELECT COUNT(*) FROM activity_registrations ar WHERE ar.activity_id = a.id AND ar.user_id = ? AND ar.status != 'cancelled') > 0 as is_registered " +
                     "FROM activities a " +
                     "LEFT JOIN users u ON a.organizer_id = u.id " +
                     "WHERE a.status = ? " +
                     "ORDER BY a.start_time DESC";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId != null ? userId : 0);
            pstmt.setString(2, status);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                activities.add(mapResultSetToActivity(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return activities;
    }

    public Activity findById(Integer id, Integer userId) {
        String sql = "SELECT a.*, u.real_name as organizer_name, " +
                     "(SELECT COUNT(*) FROM activity_registrations ar WHERE ar.activity_id = a.id AND ar.user_id = ? AND ar.status != 'cancelled') > 0 as is_registered " +
                     "FROM activities a " +
                     "LEFT JOIN users u ON a.organizer_id = u.id " +
                     "WHERE a.id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId != null ? userId : 0);
            pstmt.setInt(2, id);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return mapResultSetToActivity(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public List<Activity> findByOrganizerId(Integer organizerId) {
        List<Activity> activities = new ArrayList<>();
        String sql = "SELECT a.*, u.real_name as organizer_name " +
                     "FROM activities a " +
                     "LEFT JOIN users u ON a.organizer_id = u.id " +
                     "WHERE a.organizer_id = ? " +
                     "ORDER BY a.start_time DESC";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, organizerId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                activities.add(mapResultSetToActivity(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return activities;
    }

    public boolean update(Activity activity) {
        String sql = "UPDATE activities SET title = ?, description = ?, cover_image = ?, location = ?, " +
                     "start_time = ?, end_time = ?, max_participants = ?, status = ? WHERE id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, activity.getTitle());
            pstmt.setString(2, activity.getDescription());
            pstmt.setString(3, activity.getCoverImage());
            pstmt.setString(4, activity.getLocation());
            pstmt.setTimestamp(5, activity.getStartTime());
            pstmt.setTimestamp(6, activity.getEndTime());
            pstmt.setInt(7, activity.getMaxParticipants());
            pstmt.setString(8, activity.getStatus());
            pstmt.setInt(9, activity.getId());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean delete(Integer id) {
        String sql = "DELETE FROM activities WHERE id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean register(Integer activityId, Integer userId) {
        String sql = "INSERT INTO activity_registrations (activity_id, user_id, status) VALUES (?, ?, 'registered')";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, activityId);
            pstmt.setInt(2, userId);
            int rows = pstmt.executeUpdate();
            if (rows > 0) {
                updateParticipantCount(activityId);
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean cancelRegistration(Integer activityId, Integer userId) {
        String sql = "UPDATE activity_registrations SET status = 'cancelled' WHERE activity_id = ? AND user_id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, activityId);
            pstmt.setInt(2, userId);
            int rows = pstmt.executeUpdate();
            if (rows > 0) {
                updateParticipantCount(activityId);
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    private void updateParticipantCount(Integer activityId) {
        String sql = "UPDATE activities SET current_participants = " +
                     "(SELECT COUNT(*) FROM activity_registrations WHERE activity_id = ? AND status != 'cancelled') " +
                     "WHERE id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, activityId);
            pstmt.setInt(2, activityId);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private Activity mapResultSetToActivity(ResultSet rs) throws SQLException {
        Activity activity = new Activity();
        activity.setId(rs.getInt("id"));
        activity.setOrganizerId(rs.getInt("organizer_id"));
        activity.setTitle(rs.getString("title"));
        activity.setDescription(rs.getString("description"));
        activity.setCoverImage(rs.getString("cover_image"));
        activity.setLocation(rs.getString("location"));
        activity.setStartTime(rs.getTimestamp("start_time"));
        activity.setEndTime(rs.getTimestamp("end_time"));
        activity.setMaxParticipants(rs.getInt("max_participants"));
        activity.setCurrentParticipants(rs.getInt("current_participants"));
        activity.setStatus(rs.getString("status"));
        activity.setCreatedAt(rs.getTimestamp("created_at"));
        activity.setUpdatedAt(rs.getTimestamp("updated_at"));
        activity.setOrganizerName(rs.getString("organizer_name"));
        
        try {
            activity.setIsRegistered(rs.getBoolean("is_registered"));
        } catch (SQLException e) {
            activity.setIsRegistered(false);
        }
        
        return activity;
    }
}
