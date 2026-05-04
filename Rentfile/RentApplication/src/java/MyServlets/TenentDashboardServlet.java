package MyServlets;

import MyServlets.DBConnection;
import java.io.*;
import java.sql.*;
import jakarta.servlet.*;
import jakarta.servlet.http.*;

public class TenentDashboardServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        int tenantId = 2; // replace with session ID
        resp.setContentType("text/html");
        PrintWriter out = resp.getWriter();
        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement(
                "SELECT p.title, pay.amount, pay.payment_date, pay.status FROM payments pay JOIN properties p ON pay.property_id=p.id WHERE pay.tenant_id=?");
            ps.setInt(1, tenantId);
            ResultSet rs = ps.executeQuery();

            out.println("<html><head><title>Tenant Dashboard</title><link rel='stylesheet' href='style.css'></head><body>");
            out.println("<h2>Tenant Dashboard</h2>");
            out.println("<table border='1'><tr><th>Property</th><th>Amount</th><th>Date</th><th>Status</th></tr>");
            while (rs.next()) {
                out.println("<tr><td>" + rs.getString("title") + "</td><td>₹" + rs.getDouble("amount") + "</td><td>" + rs.getDate("payment_date") + "</td><td>" + rs.getString("status") + "</td></tr>");
            }
            out.println("</table><br>");
            out.println("<a href='search_property.html'>Search Property</a> | <a href='maintenance.html'>Raise Maintenance</a>");
            out.println("</body></html>");
        } catch (Exception e) {
            e.printStackTrace(out);
        }
    }
}
