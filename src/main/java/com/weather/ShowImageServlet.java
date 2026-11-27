package com.weather;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/showImage")
public class ShowImageServlet extends HttpServlet {

    private static final String UPLOAD_DIR = "C:/WeatherUploads"; // same folder as AddPlaceServlet

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String filename = request.getParameter("file");
        if (filename == null || filename.isEmpty()) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        // Prevent path traversal by using only the base filename and verifying canonical path
        String safeName = new File(filename).getName();
        File uploadDir = new File(UPLOAD_DIR).getCanonicalFile();
        File file = new File(uploadDir, safeName).getCanonicalFile();

        if (!file.getPath().startsWith(uploadDir.getPath() + File.separator) || !file.exists() || !file.isFile()) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        String mime = getServletContext().getMimeType(file.getName());
        response.setContentType(mime != null ? mime : "application/octet-stream");
        response.setContentLengthLong(file.length());
        try (FileInputStream fis = new FileInputStream(file)) {
            fis.transferTo(response.getOutputStream());
        }
    }
}
