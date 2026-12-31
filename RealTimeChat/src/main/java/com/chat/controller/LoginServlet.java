package com.chat.controller;

import com.chat.dao.UserDAO;
import com.chat.model.User;
import com.chat.util.PasswordUtil;
import com.chat.util.SessionUtil;
import com.chat.util.ValidationUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;

/**
 * Handles user login, session creation, and an optional "remember me"
 * cookie (stores only the email, never the password).
 */
public class LoginServlet extends HttpServlet {

	private static final long serialVersionUID = 1L;
	
    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (SessionUtil.isLoggedIn(request)) {
            response.sendRedirect(request.getContextPath() + "/dashboard");
            return;
        }
        request.getRequestDispatcher("/login.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String email = request.getParameter("email");
        String password = request.getParameter("password");
        boolean rememberMe = "on".equals(request.getParameter("rememberMe"));

        if (!ValidationUtil.isValidEmail(email) || !ValidationUtil.isNotEmpty(password)) {
            forwardWithError(request, response, "Please enter a valid email and password.");
            return;
        }

        try {
            User user = userDAO.findByEmail(email.trim().toLowerCase());
            if (user == null || !PasswordUtil.verifyPassword(password, user.getPassword())) {
                forwardWithError(request, response, "Invalid email or password.");
                return;
            }

            HttpSession session = request.getSession(true);
            session.setAttribute(SessionUtil.SESSION_USER_ID, user.getId());
            session.setAttribute(SessionUtil.SESSION_USER_NAME, user.getFullName());
            session.setAttribute(SessionUtil.SESSION_USER_EMAIL, user.getEmail());
            session.setAttribute(SessionUtil.SESSION_USER_IMAGE, user.getProfileImage());
            session.setMaxInactiveInterval(30 * 60);

            userDAO.updateStatus(user.getId(), "ONLINE");

            if (rememberMe) {
                Cookie cookie = new Cookie("rememberEmail", user.getEmail());
                cookie.setMaxAge(60 * 60 * 24 * 30); // 30 days
                cookie.setHttpOnly(true);
                cookie.setPath(request.getContextPath() + "/");
                response.addCookie(cookie);
            }

            response.sendRedirect(request.getContextPath() + "/dashboard");
        } catch (SQLException e) {
            request.setAttribute("errorDetail", e.getMessage());
            request.getRequestDispatcher("/500.jsp").forward(request, response);
            e.printStackTrace();
        }
    }

    private void forwardWithError(HttpServletRequest request, HttpServletResponse response, String message)
            throws ServletException, IOException {
        request.setAttribute("error", message);
        request.getRequestDispatcher("/login.jsp").forward(request, response);
    }
}
