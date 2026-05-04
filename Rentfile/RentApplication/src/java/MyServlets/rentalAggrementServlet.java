package MyServlets;

import java.io.*;
import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import jakarta.servlet.*;
import jakarta.servlet.http.*;

public class rentalAggrementServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();

        String propertyIdParam = request.getParameter("property_id");
        String tenantCode = request.getParameter("tenant_code");

        if (propertyIdParam == null || tenantCode == null || propertyIdParam.trim().isEmpty() || tenantCode.trim().isEmpty()) {
            out.println("<h3 style='color:red;'>Error: Property ID and Tenant Code are required!</h3>");
            return;
        }

        int propertyId;
        try {
            propertyId = Integer.parseInt(propertyIdParam.trim());
        } catch (NumberFormatException e) {
            out.println("<h3 style='color:red;'>Error: Invalid Property ID!</h3>");
            return;
        }

        try (Connection conn = DBConnection.getConnection()) {

            // Tenant details (using user_code)
            String tenantQuery = "SELECT username, user_code FROM users WHERE user_code = ?";
            PreparedStatement psTenant = conn.prepareStatement(tenantQuery);
            psTenant.setString(1, tenantCode.trim());
            ResultSet rsTenant = psTenant.executeQuery();

            if (!rsTenant.next()) {
                out.println("<h3 style='color:red;'>Error: Tenant not found!</h3>");
                return;
            }

            String tenantName = rsTenant.getString("username");
            String tenantUserCode = rsTenant.getString("user_code");

            // Property details
            String propQuery = "SELECT title, location, city, rent, available_from, available_to, price_to_sell FROM property WHERE id = ?";
            PreparedStatement psProp = conn.prepareStatement(propQuery);
            psProp.setInt(1, propertyId);
            ResultSet rsProp = psProp.executeQuery();

            if (!rsProp.next()) {
                out.println("<h3 style='color:red;'>Error: Property not found!</h3>");
                return;
            }

            String title = rsProp.getString("title");
            String location = rsProp.getString("location");
            String city = rsProp.getString("city");
            double rent = rsProp.getDouble("rent");
            double priceToSell = rsProp.getDouble("price_to_sell");
            Date availableFrom = rsProp.getDate("available_from");
            Date availableTo = rsProp.getDate("available_to");

            // Get current date
            LocalDate today = LocalDate.now();
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd MMMM yyyy");
            String currentDate = today.format(formatter);

            // Generate HTML Rental Agreement
            out.println("<!DOCTYPE html>");
            out.println("<html>");
            out.println("<head>");
            out.println("<title>Rental Agreement</title>");
            out.println("<style>");
            out.println("body { font-family: Arial, sans-serif; background-color: #f5f5f5; padding: 20px; }");
            out.println(".agreement { background: #fff; padding: 30px; border-radius: 10px; box-shadow: 0 0 15px rgba(0,0,0,0.2); max-width: 900px; margin: auto; position: relative; }");
            out.println("h2, h3 { color: #333; }");
            out.println("table { width: 100%; border-collapse: collapse; margin-bottom: 20px; }");
            out.println("th, td { border: 1px solid #ccc; padding: 10px; text-align: left; }");
            out.println("th { background-color: #007BFF; color: white; }");
            out.println(".section { margin-top: 20px; }");
            out.println(".signatures { margin-top: 40px; }");
            out.println(".sign-box { display: inline-block; width: 40%; margin-right: 10%; text-align: center; }");
            out.println(".print-btn { position: absolute; top: 20px; right: 20px; padding: 10px 20px; background-color: #28a745; color: white; border: none; cursor: pointer; border-radius: 5px; }");
            out.println(".print-btn:hover { opacity: 0.9; }");
            out.println("</style>");
            out.println("<script>");
            out.println("function printAgreement() { window.print(); }");
            out.println("</script>");
            out.println("</head>");
            out.println("<body>");
            out.println("<div class='agreement'>");

            // Print button at top-right
            out.println("<button class='print-btn' onclick='printAgreement()'>Print</button>");

            // Agreement heading with current date
            out.println("<h2>Rental Agreement</h2>");
            out.println("<p>This Rental Agreement is made between the Property Owner and the Tenant on <strong>" + currentDate + "</strong>.</p>");

            // Tenant Details
            out.println("<div class='section'>");
            out.println("<h3>Tenant Details</h3>");
            out.println("<table>");
            out.println("<tr><th>Name</th><th>User Code</th></tr>");
            out.println("<tr><td>" + tenantName + "</td><td>" + tenantUserCode + "</td></tr>");
            out.println("</table>");
            out.println("</div>");

            // Property Details
            out.println("<div class='section'>");
            out.println("<h3>Property Details</h3>");
            out.println("<table>");
            out.println("<tr><th>Title</th><th>Location</th><th>City</th><th>Rent</th><th>Price to Sell</th><th>Available From</th><th>Available To</th></tr>");
            out.println("<tr><td>" + title + "</td><td>" + location + "</td><td>" + city + "</td><td>₹" + rent + "</td><td>₹" + priceToSell + "</td><td>" + availableFrom + "</td><td>" + availableTo + "</td></tr>");
            out.println("</table>");
            out.println("</div>");

            // Terms & Conditions
            out.println("<div class='section'>");
            out.println("<h3>Terms and Conditions</h3>");
            out.println("<ul>");
            out.println("<li>The tenant agrees to pay rent on time.</li>");
            out.println("<li>Security deposit may be collected by the owner.</li>");
            out.println("<li>The tenant agrees to maintain the property in good condition.</li>");
            out.println("<li>Any damage caused by the tenant will be repaired at the tenant's cost.</li>");
            out.println("<li>Lease termination requires a 30-day prior notice.</li>");
            out.println("</ul>");
            out.println("</div>");

            // Signatures
            out.println("<div class='section signatures'>");
            out.println("<div class='sign-box'>Owner Signature<br><br>__________________</div>");
            out.println("<div class='sign-box'>Tenant Signature<br><br>__________________</div>");
            out.println("</div>");

            out.println("</div>"); // agreement div
            out.println("</body>");
            out.println("</html>");

        } catch (Exception e) {
            e.printStackTrace(out);
        }
    }
}
