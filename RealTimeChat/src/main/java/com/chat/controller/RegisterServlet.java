package com.chat.controller;

import com.chat.dao.UserDAO;
import com.chat.model.User;
import com.chat.util.PasswordUtil;
import com.chat.util.ValidationUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;

/**
 * Handles new user registration:
 * - Server-side validation (never trust the client)
 * - Email uniqueness check
 * - Password hashing before persistence
 */
public class RegisterServlet extends HttpServlet {
	
	private static final long serialVersionUID = 1L;
	
    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.getRequestDispatcher("/register.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String fullName = request.getParameter("fullName");
        String email = request.getParameter("email");
        String password = request.getParameter("password");
        String confirmPassword = request.getParameter("confirmPassword");

        try {
            if (!ValidationUtil.isValidFullName(fullName)) {
                forwardWithError(request, response, "Please enter a valid full name.");
                return;
            }
            if (!ValidationUtil.isValidEmail(email)) {
                forwardWithError(request, response, "Please enter a valid email address.");
                return;
            }
            if (!ValidationUtil.isValidPassword(password)) {
                forwardWithError(request, response,
                        "Password must be at least 8 characters and include uppercase, lowercase, a digit and a special character.");
                return;
            }
            if (password == null || !password.equals(confirmPassword)) {
                forwardWithError(request, response, "Passwords do not match.");
                return;
            }
            if (userDAO.emailExists(email.trim().toLowerCase())) {
                forwardWithError(request, response, "This email is already registered. Please log in instead.");
                return;
            }

            User user = new User();
            user.setFullName(ValidationUtil.sanitize(fullName.trim()));
            user.setEmail(email.trim().toLowerCase());
            user.setPassword(PasswordUtil.hashPassword(password));

            boolean created = userDAO.registerUser(user);
            if (created) {
                request.setAttribute("success", "Registration successful! Please log in.");
                request.getRequestDispatcher("/login.jsp").forward(request, response);
            } else {
                forwardWithError(request, response, "Registration failed. Please try again.");
            }
        } catch (SQLException e) {
            request.setAttribute("errorDetail", e.getMessage());
            request.getRequestDispatcher("/500.jsp").forward(request, response);
            e.printStackTrace();
        }
    }

    private void forwardWithError(HttpServletRequest request, HttpServletResponse response, String message)
            throws ServletException, IOException {
        request.setAttribute("error", message);
        request.getRequestDispatcher("/register.jsp").forward(request, response);
    }
}
