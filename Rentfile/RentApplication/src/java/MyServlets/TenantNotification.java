package MyServlets;

import java.io.*;
import java.sql.*;
import jakarta.servlet.*;
import jakarta.servlet.http.*;

public class TenantNotification extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();

        String deleteId = request.getParameter("deleteId"); // Check if delete action is requested

        try (Connection conn = DBConnection.getConnection()) {

            // ✅ Handle delete request
            if (deleteId != null) {
                try (PreparedStatement psDel = conn.prepareStatement("DELETE FROM owner_messages WHERE id = ?")) {
                    psDel.setInt(1, Integer.parseInt(deleteId));
                    psDel.executeUpdate();
                }
            }

            // ✅ Display notifications
            String sql = "SELECT id, owner_name, address, email, phone, message, created_at FROM owner_messages ORDER BY created_at DESC";
            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                // HTML structure with improved design
                out.println("<html><head><title>Tenant Notifications</title>");
                out.println("<style>");
                out.println("body { font-family: 'Poppins', sans-serif; background: linear-gradient(135deg, #f0f4f8, #d9e4f5); margin:0; padding:0; }");
                out.println(".container { width:90%; max-width:1000px; margin:40px auto; background:#fff; padding:30px; border-radius:16px; box-shadow:0 4px 15px rgba(0,0,0,0.1); }");
                out.println("h2 { text-align:center; color:#2c3e50; margin-bottom:30px; font-size:28px; }");
                out.println(".card { border-left:6px solid #3498db; padding:18px 22px; margin-bottom:20px; background:#f9fcff; border-radius:10px; transition:transform 0.2s, box-shadow 0.2s; }");
                out.println(".card:hover { transform:translateY(-4px); box-shadow:0 2px 10px rgba(0,0,0,0.1); }");
                out.println(".owner { font-weight:600; color:#2e7d32; font-size:18px; }");
                out.println(".info { color:#555; margin:4px 0; }");
                out.println(".message { background:#eef6ff; padding:10px; border-radius:8px; margin-top:8px; color:#333; }");
                out.println(".timestamp { font-size:13px; color:#888; margin-top:6px; }");
                out.println(".actions { margin-top:10px; text-align:right; }");
                out.println(".btn { display:inline-block; padding:8px 14px; border:none; border-radius:6px; cursor:pointer; font-weight:500; transition:all 0.3s ease; }");
                out.println(".delete-btn { background:linear-gradient(90deg, #ff4b2b, #ff416c); color:white; text-decoration:none; }");
                out.println(".delete-btn:hover { box-shadow:0 4px 12px rgba(255,75,43,0.3); transform:scale(1.05); }");
                out.println(".back-btn { display:inline-block; background:linear-gradient(90deg, #00b09b, #96c93d); color:white; padding:10px 18px; border-radius:8px; text-decoration:none; font-weight:500; margin-top:20px; }");
                out.println(".back-btn:hover { box-shadow:0 4px 12px rgba(0,176,155,0.3); transform:translateY(-2px); }");
                out.println("</style></head><body>");

                out.println("<div class='container'>");
                out.println("<h2>📩 Messages from Property Owners</h2>");

                boolean hasMessages = false;

                while (rs.next()) {
                    hasMessages = true;
                    int id = rs.getInt("id");
                    String ownerName = rs.getString("owner_name");
                    String address = rs.getString("address");
                    String email = rs.getString("email");
                    String phone = rs.getString("phone");
                    String message = rs.getString("message");
                    Timestamp createdAt = rs.getTimestamp("created_at");

                    out.println("<div class='card'>");
                    out.println("<div class='owner'>👤 " + ownerName + "</div>");
                    out.println("<div class='info'>🏠 " + address + "</div>");
                    out.println("<div class='info'>📧 " + email + "</div>");
                    out.println("<div class='info'>📞 " + phone + "</div>");
                    out.println("<div class='message'>" + message + "</div>");
                    out.println("<div class='timestamp'>🕒 Sent on: " + createdAt + "</div>");
                    out.println("<div class='actions'>");
                    out.println("<a href='TenantNotification?deleteId=" + id + "' class='delete-btn' onclick=\"return confirm('Are you sure you want to delete this message?');\">🗑 Delete</a>");
                    out.println("</div>");
                    out.println("</div>");
                }

                if (!hasMessages) {
                    out.println("<p style='text-align:center; color:#777; font-size:16px;'>No messages from owners yet.</p>");
                }

                out.println("<div style='text-align:center;'>");
                out.println("<a href='/RentApplication/MyHTML/tenant_dashboard.html' class='back-btn'>⬅ Back to Dashboard</a>");
                out.println("</div>");

                out.println("</div></body></html>");
            }

        } catch (Exception e) {
            e.printStackTrace(out);
        }
    }
}
