package MyServlets;

import java.io.*;
import java.sql.*;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.util.Base64;

public class BrokerDetailsServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();

        String url = "jdbc:mysql://localhost:3306/realestate";
        String user = "root";
        String password = "root"; // change to your DB password

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection conn = DriverManager.getConnection(url, user, password);

            String query = "SELECT p.id, p.title, p.location, p.city, p.property_type, "
                    + "p.rent, p.price_to_sell, p.description, p.available_from, p.available_to, pp.image "
                    + "FROM property p "
                    + "LEFT JOIN property_photos pp ON p.id = pp.property_id";

            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(query);

            out.println("<html><head><title>Available Properties</title>");
            out.println("<style>");
            out.println("body {font-family: Arial, sans-serif; background: #f8f9fa;}");
            out.println("h2 {text-align: center; color: #333;}");
            out.println(".property-card {border:1px solid #ccc; border-radius:10px; width:300px; padding:15px; margin:20px; background:white; box-shadow:0 2px 6px rgba(0,0,0,0.1); display:inline-block; vertical-align:top;}");
            out.println(".property-card img {width:100%; height:180px; border-radius:10px; object-fit:cover;}");
            out.println(".property-card h3 {color:#007bff;}");
            out.println("</style></head><body>");
            out.println("<h2>Available Properties</h2>");

            boolean found = false;

            while (rs.next()) {
                found = true;
                out.println("<div class='property-card'>");

                // Convert BLOB image to Base64 string
                Blob imageBlob = rs.getBlob("image");
                if (imageBlob != null) {
                    byte[] imageBytes = imageBlob.getBytes(1, (int) imageBlob.length());
                    String base64Image = Base64.getEncoder().encodeToString(imageBytes);
                    out.println("<img src='data:image/jpeg;base64," + base64Image + "' alt='Property Image'/>");
                } else {
                    out.println("<img src='https://via.placeholder.com/300x180?text=No+Image' alt='No Image'/>");
                }

                out.println("<h3>" + rs.getString("title") + "</h3>");
                out.println("<p><strong>Location:</strong> " + rs.getString("location") + ", " + rs.getString("city") + "</p>");
                out.println("<p><strong>Type:</strong> " + rs.getString("property_type") + "</p>");
                out.println("<p><strong>Rent:</strong> ₹" + rs.getBigDecimal("rent") + "</p>");
                out.println("<p><strong>Price to Sell:</strong> ₹" + rs.getBigDecimal("price_to_sell") + "</p>");
                out.println("<p><strong>Available:</strong> " + rs.getDate("available_from") + " to " + rs.getDate("available_to") + "</p>");
                out.println("<p><strong>Description:</strong><br>" + rs.getString("description") + "</p>");
                out.println("</div>");
            }

            if (!found) {
                out.println("<h3 style='text-align:center;color:red;'>No properties available at the moment.</h3>");
            }

            out.println("</body></html>");

            rs.close();
            stmt.close();
            conn.close();

        } catch (Exception e) {
            out.println("<h3 style='color:red;text-align:center;'>Error: " + e.getMessage() + "</h3>");
            e.printStackTrace(out);
        }
    }
}
