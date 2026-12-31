package com.chat.controller;

import com.chat.dao.ProfileDAO;
import com.chat.util.SessionUtil;
import org.json.JSONObject;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.SQLException;
import java.util.Set;
import java.util.UUID;

/**
 * Handles file uploads for:
 *  - Profile pictures (type=profile)
 *  - Chat attachments: images, PDFs, documents (type=chat)
 *
 * Files are stored on disk under webapp/uploads (or webapp/images for
 * profile pictures) and the relative path is returned to the client.
 */
@MultipartConfig(
        fileSizeThreshold = 1024 * 1024,      // 1 MB
        maxFileSize = 10 * 1024 * 1024,       // 10 MB per file
        maxRequestSize = 15 * 1024 * 1024
)
public class UploadFileServlet extends HttpServlet {
	
	
	private static final long serialVersionUID = 1L;
	
    private static final Set<String> ALLOWED_EXT = Set.of(
            "jpg", "jpeg", "png", "gif", "pdf", "doc", "docx", "txt", "xlsx", "pptx");

    private final ProfileDAO profileDAO = new ProfileDAO();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        PrintWriter out = response.getWriter();
        JSONObject result = new JSONObject();

        if (SessionUtil.requireLogin(request, response)) return;
        int userId = SessionUtil.getCurrentUserId(request);

        try {
            Part filePart = request.getPart("file");
            String type = request.getParameter("type"); // "profile" or "chat"

            if (filePart == null || filePart.getSize() == 0) {
                result.put("success", false).put("error", "No file selected.");
                out.print(result);
                return;
            }

            String originalName = filePart.getSubmittedFileName();
            String ext = getExtension(originalName);
            if (!ALLOWED_EXT.contains(ext.toLowerCase())) {
                result.put("success", false).put("error", "File type not allowed.");
                out.print(result);
                return;
            }

            String storedName = UUID.randomUUID() + "." + ext;
            String uploadDirName = "profile".equals(type) ? "images" : "uploads";

            String realUploadDir = getServletContext().getRealPath("/" + uploadDirName);
            File dir = new File(realUploadDir);
            if (!dir.exists()) dir.mkdirs();

            Path destination = Path.of(dir.getAbsolutePath(), storedName);
            try (var input = filePart.getInputStream()) {
                Files.copy(input, destination);
            }

            String relativePath = "/" + uploadDirName + "/" + storedName;

            if ("profile".equals(type)) {
                profileDAO.updateImage(userId, relativePath);
                request.getSession().setAttribute(SessionUtil.SESSION_USER_IMAGE, relativePath);
            }

            result.put("success", true);
            result.put("path", relativePath);
            result.put("fileName", originalName);
        } catch (SQLException e) {
            result.put("success", false).put("error", "Database error while saving file reference.");
        }

        out.print(result);
        out.flush();
    }

    private String getExtension(String fileName) {
        if (fileName == null || !fileName.contains(".")) return "";
        return fileName.substring(fileName.lastIndexOf('.') + 1);
    }
}
