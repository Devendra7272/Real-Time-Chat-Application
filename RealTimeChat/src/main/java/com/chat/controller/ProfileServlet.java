package com.chat.controller;

import com.chat.dao.ProfileDAO;
import com.chat.model.User;
import com.chat.util.SessionUtil;
import com.chat.util.ValidationUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;

/**
 * Displays and updates the logged-in user's profile (name).
 * Profile picture uploads are handled by UploadFileServlet.
 */
public class ProfileServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
	
    private final ProfileDAO profileDAO = new ProfileDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        if (SessionUtil.requireLogin(request, response)) return;
        int userId = SessionUtil.getCurrentUserId(request);

        try {
            User user = profileDAO.getProfile(userId);
            request.setAttribute("currentUser", user);
            request.getRequestDispatcher("/profile.jsp").forward(request, response);
        } catch (SQLException e) {
            request.setAttribute("errorDetail", e.getMessage());
            request.getRequestDispatcher("/500.jsp").forward(request, response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        if (SessionUtil.requireLogin(request, response)) return;
        int userId = SessionUtil.getCurrentUserId(request);
        String fullName = request.getParameter("fullName");

        try {
            if (!ValidationUtil.isValidFullName(fullName)) {
                request.setAttribute("error", "Please enter a valid name.");
                request.setAttribute("currentUser", profileDAO.getProfile(userId));
                request.getRequestDispatcher("/profile.jsp").forward(request, response);
                return;
            }
            profileDAO.updateName(userId, ValidationUtil.sanitize(fullName.trim()));
            request.getSession().setAttribute(SessionUtil.SESSION_USER_NAME, fullName.trim());
            response.sendRedirect(request.getContextPath() + "/profile");
        } catch (SQLException e) {
            request.setAttribute("errorDetail", e.getMessage());
            request.getRequestDispatcher("/500.jsp").forward(request, response);
        }
    }
}
