package com.chat.dao;

import com.chat.model.Message;
import com.chat.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for the messages table.
 */
public class MessageDAO {

    public Message saveMessage(Message message) throws SQLException {
        String sql = "INSERT INTO messages (sender_id, receiver_id, message, file_path) " +
                     "VALUES (?, ?, ?, ?) RETURNING id, created_at";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, message.getSenderId());
            ps.setInt(2, message.getReceiverId());
            ps.setString(3, message.getMessage());
            ps.setString(4, message.getFilePath());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    message.setId(rs.getInt("id"));
                    message.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
                }
            }
        }
        return message;
    }

    public List<Message> getConversation(int userA, int userB) throws SQLException {
        String sql = "SELECT m.*, u.full_name AS sender_name, u.profile_image AS sender_image " +
                     "FROM messages m JOIN users u ON u.id = m.sender_id " +
                     "WHERE m.deleted = FALSE AND " +
                     "((m.sender_id = ? AND m.receiver_id = ?) OR (m.sender_id = ? AND m.receiver_id = ?)) " +
                     "ORDER BY m.created_at ASC";
        List<Message> messages = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userA);
            ps.setInt(2, userB);
            ps.setInt(3, userB);
            ps.setInt(4, userA);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    messages.add(mapRow(rs));
                }
            }
        }
        return messages;
    }

    public List<Message> searchMessages(int currentUserId, int otherUserId, String keyword) throws SQLException {
        String sql = "SELECT m.*, u.full_name AS sender_name, u.profile_image AS sender_image " +
                     "FROM messages m JOIN users u ON u.id = m.sender_id " +
                     "WHERE m.deleted = FALSE AND " +
                     "((m.sender_id = ? AND m.receiver_id = ?) OR (m.sender_id = ? AND m.receiver_id = ?)) " +
                     "AND LOWER(m.message) LIKE ? ORDER BY m.created_at ASC";
        List<Message> messages = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, currentUserId);
            ps.setInt(2, otherUserId);
            ps.setInt(3, otherUserId);
            ps.setInt(4, currentUserId);
            ps.setString(5, "%" + keyword.toLowerCase() + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    messages.add(mapRow(rs));
                }
            }
        }
        return messages;
    }

    public boolean editMessage(int messageId, int senderId, String newText) throws SQLException {
        String sql = "UPDATE messages SET message = ?, edited = TRUE " +
                     "WHERE id = ? AND sender_id = ? AND deleted = FALSE";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, newText);
            ps.setInt(2, messageId);
            ps.setInt(3, senderId);
            return ps.executeUpdate() == 1;
        }
    }

    public boolean deleteMessage(int messageId, int senderId) throws SQLException {
        String sql = "UPDATE messages SET deleted = TRUE WHERE id = ? AND sender_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, messageId);
            ps.setInt(2, senderId);
            return ps.executeUpdate() == 1;
        }
    }
    
    
    /** Looks up a message's sender/receiver so a servlet can notify the other party over WebSocket. */
    public Message findById(int messageId) throws SQLException {
        String sql = "SELECT * FROM messages WHERE id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, messageId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                Message m = new Message();
                m.setId(rs.getInt("id"));
                m.setSenderId(rs.getInt("sender_id"));
                m.setReceiverId(rs.getInt("receiver_id"));
                m.setMessage(rs.getString("message"));
                m.setFilePath(rs.getString("file_path"));
                m.setEdited(rs.getBoolean("edited"));
                m.setDeleted(rs.getBoolean("deleted"));
                Timestamp ts = rs.getTimestamp("created_at");
                if (ts != null) m.setCreatedAt(ts.toLocalDateTime());
                return m;
            }
        }
    }
    
    /** Returns the most recent message per conversation partner for the "Recent chats" list. */
    public List<Message> getRecentChats(int userId) throws SQLException {
        String sql = "SELECT DISTINCT ON (partner_id) * FROM ( " +
                     "  SELECT m.*, u.full_name AS sender_name, u.profile_image AS sender_image, " +
                     "    CASE WHEN m.sender_id = ? THEN m.receiver_id ELSE m.sender_id END AS partner_id " +
                     "  FROM messages m JOIN users u ON u.id = m.sender_id " +
                     "  WHERE (m.sender_id = ? OR m.receiver_id = ?) AND m.deleted = FALSE " +
                     ") sub ORDER BY partner_id, created_at DESC";
        List<Message> messages = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, userId);
            ps.setInt(3, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    messages.add(mapRow(rs));
                }
            }
        }
        return messages;
    }

    private Message mapRow(ResultSet rs) throws SQLException {
        Message m = new Message();
        m.setId(rs.getInt("id"));
        m.setSenderId(rs.getInt("sender_id"));
        m.setReceiverId(rs.getInt("receiver_id"));
        m.setMessage(rs.getString("message"));
        m.setFilePath(rs.getString("file_path"));
        m.setEdited(rs.getBoolean("edited"));
        m.setDeleted(rs.getBoolean("deleted"));
        Timestamp ts = rs.getTimestamp("created_at");
        if (ts != null) m.setCreatedAt(ts.toLocalDateTime());
        m.setSenderName(rs.getString("sender_name"));
        m.setSenderImage(rs.getString("sender_image"));
        return m;
    }
}
