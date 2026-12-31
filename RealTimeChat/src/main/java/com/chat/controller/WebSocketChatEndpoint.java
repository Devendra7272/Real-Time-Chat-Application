package com.chat.controller;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.json.JSONObject;

import com.chat.dao.MessageDAO;
import com.chat.dao.NotificationDAO;
import com.chat.dao.UserDAO;
import com.chat.model.Message;

import jakarta.websocket.server.PathParam;
import jakarta.websocket.server.ServerEndpoint;
import jakarta.websocket.OnOpen;
import jakarta.websocket.OnClose;
import jakarta.websocket.OnMessage;
import jakarta.websocket.OnError;
import jakarta.websocket.Session;

/**
 * Java WebSocket endpoint powering real-time chat.
 *
 * Client connects to: ws://host:port/RealTimeChat/chatSocket/{userId}
 *
 * Supported inbound JSON message "type" values:
 *   - "message"  { type, senderId, receiverId, text, filePath }
 *   - "typing"   { type, senderId, receiverId, isTyping }
 *   - "read"     { type, senderId, receiverId }  (marks conversation read)
 *
 * Outbound events mirror these types plus "presence" for online/offline
 * updates broadcast to all connected clients.
 */
@ServerEndpoint("/chatSocket/{userId}")
public class WebSocketChatEndpoint {

    // userId -> active session (one active connection per user)
    private static final Map<Integer, Session> ONLINE_SESSIONS = new ConcurrentHashMap<>();

    private final MessageDAO messageDAO = new MessageDAO();
    private final UserDAO userDAO = new UserDAO();
    private final NotificationDAO notificationDAO = new NotificationDAO();

    @OnOpen
    public void onOpen(Session session, @PathParam("userId") int userId) {
        ONLINE_SESSIONS.put(userId, session);
        session.getUserProperties().put("userId", userId);

        try {
            userDAO.updateStatus(userId, "ONLINE");
        } catch (SQLException e) {
            // log and continue; presence is best-effort
        	e.printStackTrace();
        }

        broadcastPresence(userId, "ONLINE");
    }

    @OnMessage
    public void onMessage(String rawMessage, Session session) {
        JSONObject json = new JSONObject(rawMessage);
        String type = json.optString("type", "message");

        switch (type) {
            case "typing" -> handleTyping(json);
            case "read" -> handleRead(json);
            default -> handleChatMessage(json);
        }
    }

    @OnClose
    public void onClose(Session session, @PathParam("userId") int userId) {
        ONLINE_SESSIONS.remove(userId);
        try {
            userDAO.updateStatus(userId, "OFFLINE");
        } catch (SQLException e) {
            // best-effort
        	e.printStackTrace();
        }
        broadcastPresence(userId, "OFFLINE");
    }

    @OnError
    public void onError(Session session, Throwable throwable) {
        java.util.logging.Logger.getLogger(WebSocketChatEndpoint.class.getName())
                .warning("WebSocket error: " + throwable.getMessage());
    }

    // ===================== Handlers =====================

    private void handleChatMessage(JSONObject json) {
        int senderId = json.getInt("senderId");
        int receiverId = json.getInt("receiverId");
        String text = json.optString("text", null);
        String filePath = json.optString("filePath", null);

        try {
            Message message = new Message(senderId, receiverId, text, filePath);
            messageDAO.saveMessage(message);
            notificationDAO.createNotification(senderId, receiverId);

            JSONObject payload = new JSONObject();
            payload.put("type", "message");
            payload.put("id", message.getId());
            payload.put("senderId", senderId);
            payload.put("receiverId", receiverId);
            payload.put("text", text);
            payload.put("filePath", filePath);
            payload.put("createdAt", message.getCreatedAt().toString());

            sendToUser(receiverId, payload);
            sendToUser(senderId, payload); // echo back so sender's UI updates from a single source of truth
        } catch (SQLException e) {
            java.util.logging.Logger.getLogger(WebSocketChatEndpoint.class.getName())
                    .warning("Failed to persist message: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void handleTyping(JSONObject json) {
        int senderId = json.getInt("senderId");
        int receiverId = json.getInt("receiverId");
        boolean isTyping = json.optBoolean("isTyping", false);

        JSONObject payload = new JSONObject();
        payload.put("type", "typing");
        payload.put("senderId", senderId);
        payload.put("isTyping", isTyping);

        sendToUser(receiverId, payload);
    }

    private void handleRead(JSONObject json) {
        int senderId = json.getInt("senderId");     // the reader
        int receiverId = json.getInt("receiverId"); // the conversation partner
        try {
            notificationDAO.markAllRead(senderId, receiverId);
        } catch (SQLException e) {
            // best-effort
        	e.printStackTrace();
        }
    }

    // ===================== Helpers =====================

    public static void sendToUser(int userId, JSONObject payload) {
        Session target = ONLINE_SESSIONS.get(userId);
        if (target != null && target.isOpen()) {
            try {
                target.getBasicRemote().sendText(payload.toString());
            } catch (IOException e) {
                java.util.logging.Logger.getLogger(WebSocketChatEndpoint.class.getName())
                        .warning("Failed to send WS message to user " + userId + ": " + e.getMessage());
                e.printStackTrace();
            }
        }
    }

    private void broadcastPresence(int userId, String status) {
        JSONObject payload = new JSONObject();
        payload.put("type", "presence");
        payload.put("userId", userId);
        payload.put("status", status);

        for (Session s : ONLINE_SESSIONS.values()) {
            if (s.isOpen()) {
                try {
                    s.getBasicRemote().sendText(payload.toString());
                } catch (IOException ignored) {
                    // skip unreachable session
                	ignored.printStackTrace();
                }
            }
        }
    }
}
