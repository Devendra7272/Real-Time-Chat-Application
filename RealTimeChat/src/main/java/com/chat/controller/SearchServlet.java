package com.chat.controller;

import com.chat.dao.MessageDAO;
import com.chat.dao.UserDAO;
import com.chat.model.Message;
import com.chat.model.User;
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
 * Handles two kinds of search:
 *  - mode=users    -> search registered users by name/email
 *  - mode=messages -> search previous chat messages with a given user
 */
public class SearchServlet extends HttpServlet {
	
	private static final long serialVersionUID = 1L;
	
    private final UserDAO userDAO = new UserDAO();
    private final MessageDAO messageDAO = new MessageDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        PrintWriter out = response.getWriter();

        if (SessionUtil.requireLogin(request, response)) return;
        int currentUserId = SessionUtil.getCurrentUserId(request);

        String mode = request.getParameter("mode");
        String keyword = request.getParameter("q");
        JSONObject result = new JSONObject();

        if (keyword == null || keyword.trim().isEmpty()) {
            result.put("success", true).put("results", new JSONArray());
            out.print(result);
            return;
        }

        try {
            JSONArray arr = new JSONArray();
            if ("messages".equals(mode)) {
                int otherUserId = Integer.parseInt(request.getParameter("userId"));
                List<Message> messages = messageDAO.searchMessages(currentUserId, otherUserId, keyword.trim());
                for (Message m : messages) {
                    JSONObject obj = new JSONObject();
                    obj.put("id", m.getId());
                    obj.put("senderId", m.getSenderId());
                    obj.put("message", m.getMessage());
                    obj.put("createdAt", m.getCreatedAt().toString());
                    arr.put(obj);
                }
            } else {
                List<User> users = userDAO.searchUsers(keyword.trim(), currentUserId);
                for (User u : users) {
                    JSONObject obj = new JSONObject();
                    obj.put("id", u.getId());
                    obj.put("fullName", u.getFullName());
                    obj.put("email", u.getEmail());
                    obj.put("profileImage", u.getProfileImage());
                    obj.put("status", u.getStatus());
                    arr.put(obj);
                }
            }
            result.put("success", true).put("results", arr);
        } catch (SQLException e) {
            result.put("success", false).put("error", "Database error.");
        } catch (NumberFormatException e) {
            result.put("success", false).put("error", "Invalid user id.");
        }

        out.print(result);
        out.flush();
    }
}
