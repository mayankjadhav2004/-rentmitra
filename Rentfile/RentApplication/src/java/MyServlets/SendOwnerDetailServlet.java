package MyServlets;

import java.io.*;
import java.sql.*;
import jakarta.servlet.*;
import jakarta.servlet.http.*;

public class SendOwnerDetailServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();

        int appId = Integer.parseInt(request.getParameter("app_id"));
        String ownerName = request.getParameter("owner_name");
        String address = request.getParameter("address");
        String email = request.getParameter("email");
        String phone = request.getParameter("phone");
        String message = request.getParameter("message");

        try (Connection conn = DBConnection.getConnection()) {

            conn.setAutoCommit(false);

            try {
                // Insert owner's message into DB
                String insertSql = "INSERT INTO owner_messages (app_id, owner_name, address, email, phone, message) VALUES (?, ?, ?, ?, ?, ?)";
                try (PreparedStatement ps = conn.prepareStatement(insertSql)) {
                    ps.setInt(1, appId);
                    ps.setString(2, ownerName);
                    ps.setString(3, address);
                    ps.setString(4, email);
                    ps.setString(5, phone);
                    ps.setString(6, message);
                    ps.executeUpdate();
                }

                // Update application status to APPROVED
                String updateSql = "UPDATE applications SET status='APPROVED' WHERE id=?";
                try (PreparedStatement ps2 = conn.prepareStatement(updateSql)) {
                    ps2.setInt(1, appId);
                    ps2.executeUpdate();
                }

                conn.commit();

                // ✅ Styled Success Page
                out.println("<html><head><title>Approval Successful</title>");
                out.println("<style>");
                out.println("body { font-family:'Poppins', sans-serif; background:linear-gradient(135deg,#74ebd5,#ACB6E5); height:100vh; margin:0; display:flex; align-items:center; justify-content:center; }");
                out.println(".card { background:white; padding:40px; border-radius:12px; text-align:center; box-shadow:0 8px 20px rgba(0,0,0,0.2); width:400px; }");
                out.println("h2 { color:#2d3436; margin-bottom:20px; }");
                out.println("p { color:#555; font-size:16px; }");
                out.println(".btn { background:#0984e3; color:white; text-decoration:none; padding:10px 20px; border-radius:6px; display:inline-block; margin-top:20px; transition:0.3s; }");
                out.println(".btn:hover { background:#0652DD; }");
                out.println("</style></head><body>");
                out.println("<div class='card'>");
                out.println("<h2>✅ Application Approved</h2>");
                out.println("<p>The tenant has been notified successfully.</p>");
                out.println("<p><strong>Owner:</strong> " + ownerName + "<br>");
                out.println("<strong>Email:</strong> " + email + "<br>");
                out.println("<strong>Phone:</strong> " + phone + "</p>");
                out.println("<a href='OwnerNotificationTAble' class='btn'>Back to Dashboard</a>");
                out.println("</div></body></html>");

            } catch (Exception e) {
                conn.rollback();
                printError(out, e);
            } finally {
                conn.setAutoCommit(true);
            }

        } catch (Exception e) {
            printError(out, e);
        }
    }

    private void printError(PrintWriter out, Exception e) {
        out.println("<html><head><title>Error</title>");
        out.println("<style>");
        out.println("body { font-family:'Segoe UI', sans-serif; background:#fbeaea; display:flex; justify-content:center; align-items:center; height:100vh; }");
        out.println(".error-box { background:white; padding:30px; border-radius:10px; text-align:center; box-shadow:0 0 10px rgba(0,0,0,0.1); width:400px; }");
        out.println("h2 { color:#d63031; } p { color:#636e72; }");
        out.println(".btn { display:inline-block; margin-top:20px; text-decoration:none; background:#0984e3; color:white; padding:10px 20px; border-radius:6px; }");
        out.println("</style></head><body>");
        out.println("<div class='error-box'>");
        out.println("<h2>❌ Something went wrong</h2>");
        out.println("<p>Please try again later.</p>");
        out.println("<a href='OwnerNotificationTAble' class='btn'>Back to Dashboard</a>");
        out.println("</div></body></html>");
        e.printStackTrace(out);
    }
}
