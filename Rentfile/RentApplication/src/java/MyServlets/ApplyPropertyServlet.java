package MyServlets;

import java.io.*;
import java.sql.*;
import jakarta.servlet.*;
import jakarta.servlet.http.*;

public class ApplyPropertyServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();

        try (Connection conn = DBConnection.getConnection()) {

            String tenantCode = request.getParameter("tenant_code");
            String message = request.getParameter("message");
            String propertyIdParam = request.getParameter("property_id");

            if (tenantCode == null || tenantCode.trim().isEmpty()) {
                showError(out, "Tenant code is required!");
                return;
            }

            int propertyId;
            try {
                propertyId = Integer.parseInt(propertyIdParam);
            } catch (NumberFormatException e) {
                showError(out, "Invalid property ID!");
                return;
            }

            // Fetch owner_code of the selected property
            String ownerCode = "";
            String ownerQuery = "SELECT owner_code FROM property WHERE id=?";
            try (PreparedStatement psOwner = conn.prepareStatement(ownerQuery)) {
                psOwner.setInt(1, propertyId);
                try (ResultSet rs = psOwner.executeQuery()) {
                    if (rs.next()) {
                        ownerCode = rs.getString("owner_code");
                    } else {
                        showError(out, "Property not found!");
                        return;
                    }
                }
            }

            // Insert application record
            String insertSql = "INSERT INTO applications (property_id, tenant_code, status, message) VALUES (?, ?, 'PENDING', ?)";
            try (PreparedStatement psApp = conn.prepareStatement(insertSql)) {
                psApp.setInt(1, propertyId);
                psApp.setString(2, tenantCode);
                psApp.setString(3, message);
                int rows = psApp.executeUpdate();

                if (rows > 0) {
                    showSuccess(out, ownerCode);
                } else {
                    showError(out, "Failed to submit your application.");
                }
            }

        } catch (Exception e) {
            out.println("<html><body style='font-family:Arial;color:red;text-align:center;'>");
            out.println("<h2>Error processing request</h2>");
            out.println("<p>" + e.getMessage() + "</p>");
            out.println("</body></html>");
            e.printStackTrace(out);
        }
    }

    private void showError(PrintWriter out, String message) {
        out.println("<html><head><title>Error</title>");
        out.println("<style>body{font-family:Arial;text-align:center;background:#fbeaea;} h3{color:#d9534f;}</style>");
        out.println("</head><body>");
        out.println("<h3>" + message + "</h3>");
        out.println("<a href='/RentApplication/SearchCity'>Back to Properties</a>");
        out.println("</body></html>");
    }

    private void showSuccess(PrintWriter out, String ownerCode) {
        out.println("<html><head><title>Application Success</title>");
        out.println("<style>");
        out.println("body{font-family:Arial;text-align:center;background:#e8f9e9;}");
        out.println(".box{background:white;display:inline-block;margin-top:50px;padding:25px 40px;border-radius:12px;box-shadow:0 4px 10px rgba(0,0,0,0.1);}");
        out.println("h2{color:#2e7d32;}");
        out.println("p{color:#555;}");
        out.println("a{background:#3498db;color:white;text-decoration:none;padding:8px 16px;border-radius:6px;display:inline-block;margin-top:15px;}");
        out.println("a:hover{background:#217dbb;}");
        out.println("</style></head><body>");
        out.println("<div class='box'>");
        out.println("<h2>Application Submitted Successfully!</h2>");
        out.println("<p>The property owner (<b>" + ownerCode + "</b>) has been notified.</p>");
        out.println("<a href='/RentApplication/MyHTML/SearchCity.html'>Back to Properties</a>");
        out.println("</div></body></html>");
    }
}
