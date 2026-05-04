package MyServlets;

import java.io.*;
import java.sql.*;
import jakarta.servlet.*;
import jakarta.servlet.http.*;

public class ProcessApplication extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        int appId = Integer.parseInt(request.getParameter("app_id"));
        String action = request.getParameter("action"); // approve or reject

        try (Connection conn = DBConnection.getConnection()) {
            String status = action.equalsIgnoreCase("approve") ? "APPROVED" : "REJECTED";

            // Update application status
            String sql = "UPDATE applications SET status=? WHERE id=?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, status);
            ps.setInt(2, appId);
            ps.executeUpdate();

            // Redirect back to dashboard
            response.sendRedirect("OwnerDashboardServlet");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
