package com.chat.controller;

import com.chat.util.SessionUtil;
import org.json.JSONObject;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;

/**
 * Fallback HTTP endpoint for the typing indicator. The primary, real-time
 * path is the WebSocket "typing" event type handled directly in
 * WebSocketChatEndpoint; this servlet exists so typing.js has a working
 * endpoint even if a WebSocket connection is temporarily unavailable.
 */
public class TypingServlet extends HttpServlet {
	
	
	private static final long serialVersionUID = 1L;
	
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        PrintWriter out = response.getWriter();

        if (SessionUtil.requireLogin(request, response)) return;

        // In the fallback path we simply acknowledge; the WebSocket endpoint
        // is responsible for actually broadcasting typing status in real time.
        JSONObject result = new JSONObject();
        result.put("success", true);
        out.print(result);
        out.flush();
    }
}
