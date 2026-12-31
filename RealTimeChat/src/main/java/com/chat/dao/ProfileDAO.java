package com.chat.dao;

import com.chat.model.User;
import com.chat.util.DBConnection;

import java.sql.*;

/**
 * Data Access Object dedicated to profile read/update operations.
 * Kept separate from UserDAO to respect single-responsibility for the
 * "Profile" feature area (name/image/status), per the DAO pattern used
 * throughout this project.
 */
public class ProfileDAO {

    public User getProfile(int userId) throws SQLException {
        String sql = "SELECT id, full_name, email, profile_image, status, created_at " +
                     "FROM users WHERE id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                User u = new User();
                u.setId(rs.getInt("id"));
                u.setFullName(rs.getString("full_name"));
                u.setEmail(rs.getString("email"));
                u.setProfileImage(rs.getString("profile_image"));
                u.setStatus(rs.getString("status"));
                Timestamp ts = rs.getTimestamp("created_at");
                if (ts != null) u.setCreatedAt(ts.toLocalDateTime());
                return u;
            }
        }
    }

    public boolean updateName(int userId, String fullName) throws SQLException {
        String sql = "UPDATE users SET full_name = ? WHERE id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, fullName);
            ps.setInt(2, userId);
            return ps.executeUpdate() == 1;
        }
    }

    public boolean updateImage(int userId, String imagePath) throws SQLException {
        String sql = "UPDATE users SET profile_image = ? WHERE id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, imagePath);
            ps.setInt(2, userId);
            return ps.executeUpdate() == 1;
        }
    }
}
