package com.chat.controller;

import com.chat.dao.UserDAO;
import com.chat.util.SessionUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;

/**
 * Logs the user out: marks them OFFLINE, invalidates the session,
 * and redirects to the login page.
 */
public class LogoutServlet extends HttpServlet {

	private static final long serialVersionUID = 1L;
	
	private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Integer userId = SessionUtil.getCurrentUserId(request);
        try {
            if (userId != null) {
                userDAO.updateStatus(userId, "OFFLINE");
            }
        } catch (SQLException e) {
            // best-effort; still proceed to invalidate session
        	e.printStackTrace();
        }
        SessionUtil.invalidate(request);
        response.sendRedirect(request.getContextPath() + "/login.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doGet(request, response);
    }
}
