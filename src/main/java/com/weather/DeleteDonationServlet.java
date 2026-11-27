package com.weather;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/deleteDonation")
public class DeleteDonationServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || !"admin".equals(session.getAttribute("role"))) {
            response.sendRedirect("login.jsp");
            return;
        }

        String donationId = request.getParameter("id");
        if (donationId == null || donationId.isEmpty()) {
            response.sendRedirect("adminDashboard.jsp?error=Invalid+donation+id");
            return;
        }

        int id;
        try {
            id = Integer.parseInt(donationId);
        } catch (NumberFormatException e) {
            response.sendRedirect("adminDashboard.jsp?error=Invalid+donation+id");
            return;
        }

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM history_donations WHERE id=?")) {
            ps.setInt(1, id);
            int rows = ps.executeUpdate();

            if (rows > 0) {
                response.sendRedirect("adminDashboard.jsp?success=Donation+Deleted");
            } else {
                response.sendRedirect("adminDashboard.jsp?error=Donation+not+found");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            response.sendRedirect("adminDashboard.jsp?error=Database+error");
        }
    }
}
