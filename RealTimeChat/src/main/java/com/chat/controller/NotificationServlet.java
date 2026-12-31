package com.chat.controller;

import com.chat.dao.NotificationDAO;
import com.chat.model.Notification;
import com.chat.util.SessionUtil;
import org.json.JSONArray;
import org.json.JSONObject;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.SQLException;
import java.util.List;

/**
 * Returns the current user's unread notifications as JSON.
 * Polled periodically by notification.js to update the badge count.
 */
public class NotificationServlet extends HttpServlet {
	
	private static final long serialVersionUID = 1L;
	
    private final NotificationDAO notificationDAO = new NotificationDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        PrintWriter out = response.getWriter();

        if (SessionUtil.requireLogin(request, response)) return;
        int userId = SessionUtil.getCurrentUserId(request);

        JSONObject result = new JSONObject();
        try {
            List<Notification> unread = notificationDAO.getUnread(userId);
            JSONArray arr = new JSONArray();
            for (Notification n : unread) {
                JSONObject obj = new JSONObject();
                obj.put("id", n.getId());
                obj.put("senderId", n.getSenderId());
                obj.put("senderName", n.getSenderName());
                obj.put("createdAt", n.getCreatedAt().toString());
                arr.put(obj);
            }
            result.put("success", true);
            result.put("count", unread.size());
            result.put("notifications", arr);
        } catch (SQLException e) {
            result.put("success", false).put("error", "Database error.");
        }

        out.print(result);
        out.flush();
    }
}
