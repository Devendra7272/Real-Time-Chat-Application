package com.chat.dao;

import com.chat.model.Notification;
import com.chat.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for the notifications table.
 */
public class NotificationDAO {

    public void createNotification(int senderId, int receiverId) throws SQLException {
        String sql = "INSERT INTO notifications (sender_id, receiver_id) VALUES (?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, senderId);
            ps.setInt(2, receiverId);
            ps.executeUpdate();
        }
    }

    public List<Notification> getUnread(int receiverId) throws SQLException {
        String sql = "SELECT n.*, u.full_name AS sender_name FROM notifications n " +
                     "JOIN users u ON u.id = n.sender_id " +
                     "WHERE n.receiver_id = ? AND n.is_read = FALSE ORDER BY n.created_at DESC";
        List<Notification> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, receiverId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Notification n = new Notification();
                    n.setId(rs.getInt("id"));
                    n.setSenderId(rs.getInt("sender_id"));
                    n.setReceiverId(rs.getInt("receiver_id"));
                    n.setRead(rs.getBoolean("is_read"));
                    n.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
                    n.setSenderName(rs.getString("sender_name"));
                    list.add(n);
                }
            }
        }
        return list;
    }

    public int countUnread(int receiverId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM notifications WHERE receiver_id = ? AND is_read = FALSE";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, receiverId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    public void markAllRead(int receiverId, int senderId) throws SQLException {
        String sql = "UPDATE notifications SET is_read = TRUE WHERE receiver_id = ? AND sender_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, receiverId);
            ps.setInt(2, senderId);
            ps.executeUpdate();
        }
    }
}
