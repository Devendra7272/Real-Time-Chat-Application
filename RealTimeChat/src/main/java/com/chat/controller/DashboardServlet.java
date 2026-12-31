package com.chat.controller;

import com.chat.dao.MessageDAO;
import com.chat.dao.NotificationDAO;
import com.chat.dao.UserDAO;
import com.chat.model.Message;
import com.chat.model.User;
import com.chat.util.SessionUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

/**
 * Loads the dashboard: welcome message, profile summary, online/offline
 * users list, and recent chats.
 */
public class DashboardServlet extends HttpServlet {
	
	private static final long serialVersionUID = 1L;

    private final UserDAO userDAO = new UserDAO();
    private final MessageDAO messageDAO = new MessageDAO();
    private final NotificationDAO notificationDAO = new NotificationDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        if (SessionUtil.requireLogin(request, response)) return;

        int userId = SessionUtil.getCurrentUserId(request);

        try {
            User currentUser = userDAO.findById(userId);
            List<User> allUsers = userDAO.findAllExcept(userId);
            List<Message> recentChats = messageDAO.getRecentChats(userId);
            int unreadCount = notificationDAO.countUnread(userId);

            request.setAttribute("currentUser", currentUser);
            request.setAttribute("allUsers", allUsers);
            request.setAttribute("recentChats", recentChats);
            request.setAttribute("unreadCount", unreadCount);

            request.getRequestDispatcher("/dashboard.jsp").forward(request, response);
        } catch (SQLException e) {
            request.setAttribute("errorDetail", e.getMessage());
            request.getRequestDispatcher("/500.jsp").forward(request, response);
        }
    }
}
