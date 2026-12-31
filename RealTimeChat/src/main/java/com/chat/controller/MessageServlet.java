package com.chat.controller;

import com.chat.dao.MessageDAO;
import com.chat.util.SessionUtil;
import com.chat.util.ValidationUtil;
import org.json.JSONObject;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.SQLException;
import com.chat.model.Message;


/**
 * Handles message edit and delete actions (JSON responses, called via
 * fetch() from chat.js). Real-time delivery of new messages happens over
 * WebSocket (see WebSocketChatEndpoint); this servlet covers the
 * request/response style actions that don't need a live socket.
 */
public class MessageServlet extends HttpServlet {
	
	
	private static final long serialVersionUID = 1L;
	
    private final MessageDAO messageDAO = new MessageDAO();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        PrintWriter out = response.getWriter();

        if (SessionUtil.requireLogin(request, response)) return;
        int currentUserId = SessionUtil.getCurrentUserId(request);

        String action = request.getParameter("action");
        JSONObject result = new JSONObject();

        try {
            if ("edit".equals(action)) {
                int messageId = Integer.parseInt(request.getParameter("messageId"));
                String newText = ValidationUtil.sanitize(request.getParameter("text"));
                if (!ValidationUtil.isNotEmpty(newText)) {
                    result.put("success", false).put("error", "Message cannot be empty.");
                } else {
                	boolean ok = messageDAO.editMessage(messageId, currentUserId, newText);
                    result.put("success", ok);
                    if (ok) {
                        broadcastChange(messageId, currentUserId, "edit", newText);
                    }
                }
            } else if ("delete".equals(action)) {
                int messageId = Integer.parseInt(request.getParameter("messageId"));
                boolean ok = messageDAO.deleteMessage(messageId, currentUserId);
                result.put("success", ok);
                if (ok) {
                    broadcastChange(messageId, currentUserId, "delete", null);
                }
            } else {
                result.put("success", false).put("error", "Unknown action.");
            }
        } catch (NumberFormatException e) {
            result.put("success", false).put("error", "Invalid message id.");
        } catch (SQLException e) {
            result.put("success", false).put("error", "Database error.");
        }

        out.print(result);
        out.flush();
        
    }
    
    /** Notifies both participants of the conversation over WebSocket so open chat windows update live. */
    private void broadcastChange(int messageId, int currentUserId, String eventType, String newText) throws SQLException {
        Message message = messageDAO.findById(messageId);
        if (message == null) return;

        int otherUserId = message.getSenderId() == currentUserId ? message.getReceiverId() : message.getSenderId();

        JSONObject payload = new JSONObject();
        payload.put("type", eventType);
        payload.put("messageId", messageId);
        if ("edit".equals(eventType)) {
            payload.put("text", newText);
        }

        WebSocketChatEndpoint.sendToUser(otherUserId, payload);
        WebSocketChatEndpoint.sendToUser(currentUserId, payload); // keep the editor's own other tabs in sync too
    }
}
