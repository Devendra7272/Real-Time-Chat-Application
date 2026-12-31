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
 * Opens a private conversation between the logged-in user and another
 * selected user, loading prior chat history from PostgreSQL.
 */
public class ChatServlet extends HttpServlet {

	private static final long serialVersionUID = 1L;
	
    private final UserDAO userDAO = new UserDAO();
    private final MessageDAO messageDAO = new MessageDAO();
    private final NotificationDAO notificationDAO = new NotificationDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        if (SessionUtil.requireLogin(request, response)) return;

        int currentUserId = SessionUtil.getCurrentUserId(request);
        String otherIdParam = request.getParameter("userId");

        if (otherIdParam == null || !otherIdParam.matches("\\d+")) {
            response.sendRedirect(request.getContextPath() + "/dashboard");
            return;
        }
        int otherUserId = Integer.parseInt(otherIdParam);

        try {
            User otherUser = userDAO.findById(otherUserId);
            if (otherUser == null) {
                response.sendRedirect(request.getContextPath() + "/dashboard");
                return;
            }

            List<Message> history = messageDAO.getConversation(currentUserId, otherUserId);
            notificationDAO.markAllRead(currentUserId, otherUserId);

            request.setAttribute("otherUser", otherUser);
            request.setAttribute("history", history);
            request.setAttribute("currentUser", userDAO.findById(currentUserId));

            request.getRequestDispatcher("/chat.jsp").forward(request, response);
        } catch (SQLException e) {
            request.setAttribute("errorDetail", e.getMessage());
            request.getRequestDispatcher("/500.jsp").forward(request, response);
            e.printStackTrace();
        }
    }
}
