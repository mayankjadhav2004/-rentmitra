package MyServlets;

import MyServlets.DBConnection;
import java.io.*;
import java.sql.*;
import jakarta.servlet.*;
import jakarta.servlet.http.*;

public class OwnerDashboardServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        int ownerId = 1; // replace with session user ID
        resp.setContentType("text/html");
        PrintWriter out = resp.getWriter();
        try (Connection con = DBConnection.getConnection()) {
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery("SELECT COUNT(*) AS total FROM properties WHERE owner_id=" + ownerId);
            rs.next();
            int propertyCount = rs.getInt("total");

            rs = st.executeQuery("SELECT COUNT(*) AS total FROM payments WHERE owner_id=" + ownerId + " AND status='PAID'");
            rs.next();
            int payments = rs.getInt("total");

            rs = st.executeQuery("SELECT COUNT(*) AS total FROM maintenance WHERE owner_id=" + ownerId + " AND status='OPEN'");
            rs.next();
            int openMaint = rs.getInt("total");

            out.println("<html><head><link rel='stylesheet' href='style.css'></head><body>");
            out.println("<h1>Owner Dashboard</h1>");
            out.println("<div class='card'>Properties Listed: " + propertyCount + "</div>");
            out.println("<div class='card'>Total Payments Received: " + payments + "</div>");
            out.println("<div class='card'>Open Maintenance Requests: " + openMaint + "</div>");
            out.println("<br><a href='add_property.html'>Add Property</a> | <a href='viewProperties'>View Properties</a>");
            out.println("</body></html>");
        } catch (Exception e) {
            e.printStackTrace(out);
        }
    }
}
