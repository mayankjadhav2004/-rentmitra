package MyServlets;

import java.io.*;
import java.sql.*;
import java.util.Base64;
import jakarta.servlet.*;
import jakarta.servlet.http.*;

public class ViewPropertyServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();

        try (Connection conn = DBConnection.getConnection()) {

            String sql = "SELECT p.id, p.title, p.location, p.city, p.property_type, p.rent, " +
                         "p.price_to_sell, p.available_from, p.available_to, p.description, pp.image " +
                         "FROM property p " +
                         "LEFT JOIN property_photos pp ON p.id = pp.property_id";

            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                // HTML header and styles
                out.println("<!DOCTYPE html>");
                out.println("<html>");
                out.println("<head>");
                out.println("<title>Properties</title>");
                out.println("<style>");
                out.println("body { font-family: Arial, sans-serif; background-color: #f4f4f4; margin: 20px; }");
                out.println("h2 { color: #333; }");
                out.println("table { border-collapse: collapse; width: 100%; background-color: #fff; }");
                out.println("th, td { border: 1px solid #ccc; padding: 10px; text-align: center; }");
                out.println("th { background-color: #007BFF; color: white; }");
                out.println("td img { width: 250px; height: auto; border-radius: 5px; box-shadow: 2px 2px 5px rgba(0,0,0,0.3); }");
                out.println("tr:hover { background-color: #f1f1f1; }");
                out.println("</style>");
                out.println("</head>");
                out.println("<body>");
                out.println("<h2>Available Properties</h2>");
                out.println("<table>");
                out.println("<tr>");
                out.println("<th>Title</th><th>Location</th><th>City</th><th>Type</th><th>Rent</th><th>Price to Sell</th>");
                out.println("<th>Available From</th><th>Available To</th><th>Description</th><th>Photo</th>");
                out.println("</tr>");

                boolean hasProperties = false;

                while (rs.next()) {
                    hasProperties = true;
                    String title = rs.getString("title");
                    String location = rs.getString("location");
                    String city = rs.getString("city");
                    String type = rs.getString("property_type");
                    double rent = rs.getDouble("rent");
                    double priceToSell = rs.getDouble("price_to_sell");
                    Date fromDate = rs.getDate("available_from");
                    Date toDate = rs.getDate("available_to");
                    String description = rs.getString("description");

                    Blob blob = rs.getBlob("image");
                    String base64Image = "";
                    if (blob != null) {
                        byte[] imgBytes = blob.getBytes(1, (int) blob.length());
                        base64Image = Base64.getEncoder().encodeToString(imgBytes);
                    }

                    out.println("<tr>");
                    out.println("<td>" + title + "</td>");
                    out.println("<td>" + location + "</td>");
                    out.println("<td>" + city + "</td>");
                    out.println("<td>" + type + "</td>");
                    out.println("<td>₹" + rent + "</td>");
                    out.println("<td>₹" + priceToSell + "</td>");
                    out.println("<td>" + fromDate + "</td>");
                    out.println("<td>" + toDate + "</td>");
                    out.println("<td>" + description + "</td>");
                    if (!base64Image.isEmpty()) {
                        out.println("<td><img src='data:image/jpeg;base64," + base64Image + "' /></td>");
                    } else {
                        out.println("<td>No Image</td>");
                    }
                    out.println("</tr>");
                }

                if (!hasProperties) {
                    out.println("<tr><td colspan='10'>No properties found.</td></tr>");
                }

                out.println("</table>");
                out.println("</body>");
                out.println("</html>");
            }

        } catch (Exception e) {
            e.printStackTrace(out);
        }
    }
}
