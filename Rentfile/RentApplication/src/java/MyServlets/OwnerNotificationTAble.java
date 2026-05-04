package MyServlets;

import java.io.*;
import java.sql.*;
import jakarta.servlet.*;
import jakarta.servlet.http.*;

public class OwnerNotificationTAble extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();

        try (Connection conn = DBConnection.getConnection()) {

            // Start HTML + CSS
            out.println("<html><head><title>Owner Dashboard</title>");
            out.println("<style>");
            out.println("body {"
                    + "font-family: 'Poppins', sans-serif;"
                    + "background: linear-gradient(135deg, #74ebd5, #ACB6E5);"
                    + "margin: 0;"
                    + "padding: 40px;"
                    + "color: #333;"
                    + "}");
            out.println("h2 { text-align: center; color: #003366; font-size: 32px; margin-bottom: 30px; }");
            out.println("h3 { color: #004d66; margin-top: 40px; border-left: 5px solid #004d66; padding-left: 10px; }");
            out.println(".notif, .card {"
                    + "background: rgba(255, 255, 255, 0.9);"
                    + "border-radius: 12px;"
                    + "padding: 15px 20px;"
                    + "margin: 15px auto;"
                    + "max-width: 750px;"
                    + "box-shadow: 0 4px 12px rgba(0,0,0,0.1);"
                    + "transition: transform 0.2s ease;"
                    + "}");
            out.println(".notif:hover, .card:hover { transform: translateY(-4px); }");
            out.println(".notif small { color: #666; font-size: 12px; }");
            out.println(".notif strong { color: #007bff; }");
            out.println(".card b { color: #004d66; }");
            out.println(".btn {"
                    + "display: inline-block;"
                    + "padding: 10px 20px;"
                    + "margin-top: 10px;"
                    + "margin-right: 10px;"
                    + "text-decoration: none;"
                    + "border-radius: 30px;"
                    + "font-weight: 500;"
                    + "transition: all 0.3s ease;"
                    + "}");
            out.println(".btn:hover { transform: translateY(-2px); }");
            out.println(".btn { background: linear-gradient(90deg, #00b09b, #96c93d); color: white; }");
            out.println(".btn.reject { background: linear-gradient(90deg, #ff416c, #ff4b2b); color: white; }");
            out.println(".btn.reject:hover { box-shadow: 0 4px 12px rgba(255, 75, 43, 0.4); }");
            out.println(".btn:hover { box-shadow: 0 4px 12px rgba(0,176,155,0.4); }");
            out.println("</style></head><body>");

            out.println("<h2>🏠 Owner Dashboard</h2>");

            // Notifications Section
            String notifQuery = "SELECT * FROM notifications ORDER BY created_at DESC";
            try (PreparedStatement psNotif = conn.prepareStatement(notifQuery);
                 ResultSet rsNotif = psNotif.executeQuery()) {

                out.println("<h3>📬 Notifications</h3>");
                boolean hasNotif = false;
                while (rsNotif.next()) {
                    hasNotif = true;
                    String message = rsNotif.getString("message");
                    Timestamp created = rsNotif.getTimestamp("created_at");
                    boolean read = rsNotif.getBoolean("is_read");

                    out.println("<div class='notif'>");
                    out.println("<p>" + message + "</p>");
                    out.println("<small>Received: " + created + "</small><br>");
                    out.println(read ? "<span style='color:green;'>✅ Read</span>" 
                                     : "<strong>🆕 New</strong>");
                    out.println("</div>");
                }
                if (!hasNotif) {
                    out.println("<p style='text-align:center;color:#666;'>No notifications found.</p>");
                }
            }

            // Applications Section
            String appQuery = "SELECT a.id, a.message, a.applied_at, u.username AS tenant_name, p.title AS property_title "
                    + "FROM applications a "
                    + "JOIN users u ON a.tenant_code = u.user_code "
                    + "JOIN property p ON a.property_id = p.id "
                    + "WHERE a.status='PENDING' "
                    + "ORDER BY a.applied_at DESC";

            try (PreparedStatement psApp = conn.prepareStatement(appQuery);
                 ResultSet rsApp = psApp.executeQuery()) {

                out.println("<h3>📝 Pending Tenant Applications</h3>");
                boolean hasApps = false;

                while (rsApp.next()) {
                    hasApps = true;
                    int appId = rsApp.getInt("id");
                    String tenantName = rsApp.getString("tenant_name");
                    String propertyTitle = rsApp.getString("property_title");
                    String message = rsApp.getString("message");
                    Timestamp appliedAt = rsApp.getTimestamp("applied_at");

                    out.println("<div class='card'>");
                    out.println("<b>Property:</b> " + propertyTitle + "<br>");
                    out.println("<b>Tenant:</b> " + tenantName + "<br>");
                    out.println("<b>Message:</b> " + message + "<br>");
                    out.println("<b>Applied at:</b> " + appliedAt + "<br><br>");
                    out.println("<a class='btn' href='/RentApplication/MyHTML/OwnerForm.html?action=approve&appId=" + appId + "'>✅ Approve</a>");
                    out.println("<a class='btn reject' href='/RentApplication/MyHTML/OwnerFormReject.html?action=reject&appId=" + appId + "'>❌ Reject</a>");
                    out.println("</div>");
                }

                if (!hasApps) {
                    out.println("<p style='text-align:center;color:#666;'>No pending applications.</p>");
                }
            }

            out.println("</body></html>");

        } catch (Exception e) {
            e.printStackTrace(out);
        }
    }
}
