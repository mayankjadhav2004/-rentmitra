package MyServlets;

import java.io.*;
import java.sql.*;
import jakarta.servlet.*;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.http.*;

@MultipartConfig
public class RentPaymentServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("text/html");
        PrintWriter out = resp.getWriter();

        int tenantId = Integer.parseInt(req.getParameter("tenant_id"));
        int propertyId = Integer.parseInt(req.getParameter("property_id"));
        int ownerId = Integer.parseInt(req.getParameter("owner_id"));
        double amount = Double.parseDouble(req.getParameter("amount"));
        String method = req.getParameter("method");
        String status = "PAID";
        Date paymentDate = Date.valueOf(req.getParameter("payment_date"));

        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement(
                "INSERT INTO payments(property_id, tenant_id, owner_id, amount, payment_date, method, status) VALUES (?, ?, ?, ?, ?, ?, ?)");
            ps.setInt(1, propertyId);
            ps.setInt(2, tenantId);
            ps.setInt(3, ownerId);
            ps.setDouble(4, amount);
            ps.setDate(5, paymentDate);
            ps.setString(6, method);
            ps.setString(7, status);

            int rows = ps.executeUpdate();

            if (rows > 0) {
                // Show the receipt directly on browser
                out.println("<html><head><title>Rent Receipt</title>");
                out.println("<style>");
                out.println("body { font-family: Arial; background:#f4f6f8; text-align:center; }");
                out.println(".receipt { background:white; display:inline-block; padding:20px 40px; margin-top:50px; border-radius:10px; box-shadow:0 2px 10px rgba(0,0,0,0.1); }");
                out.println("h2 { color:#333; }");
                out.println("table { margin:auto; border-collapse:collapse; }");
                out.println("td { padding:6px 10px; }");
                out.println("button { margin-top:15px; background:#007bff; color:white; border:none; padding:8px 16px; border-radius:5px; cursor:pointer; }");
                out.println("</style></head><body>");

                out.println("<div class='receipt'>");
                out.println("<h2>Rent Payment Receipt</h2>");
                out.println("<table>");
                out.println("<tr><td><b>Property ID:</b></td><td>" + propertyId + "</td></tr>");
                out.println("<tr><td><b>Tenant ID:</b></td><td>" + tenantId + "</td></tr>");
                out.println("<tr><td><b>Owner ID:</b></td><td>" + ownerId + "</td></tr>");
                out.println("<tr><td><b>Amount Paid:</b></td><td>₹" + amount + "</td></tr>");
                out.println("<tr><td><b>Payment Method:</b></td><td>" + method + "</td></tr>");
                out.println("<tr><td><b>Payment Date:</b></td><td>" + paymentDate + "</td></tr>");
                out.println("<tr><td><b>Status:</b></td><td>" + status + "</td></tr>");
                out.println("</table>");
                out.println("<button onclick='window.print()'>Print Receipt</button><br>");
                out.println("<button onclick=\"window.location.href='tenant_dashboard.html'\">Go Back</button>");
                out.println("</div>");
                out.println("</body></html>");
            } else {
                out.println("<script>alert('Payment not recorded. Try again.');window.location='rent_payment.html';</script>");
            }
        } catch (Exception e) {
            e.printStackTrace(out);
            out.println("<p>Error: " + e.getMessage() + "</p>");
        }
    }
}
