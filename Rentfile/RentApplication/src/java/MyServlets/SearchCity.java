package MyServlets;

import java.io.*;
import java.sql.*;
import java.util.Base64;
import jakarta.servlet.*;
import jakarta.servlet.http.*;

public class SearchCity extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException {
        res.setContentType("text/html;charset=UTF-8");
        PrintWriter out = res.getWriter();

        String city = req.getParameter("city");

        try (Connection con = DBConnection.getConnection()) {

            String sql = "SELECT p.id, p.title, p.location, p.city, p.property_type, p.rent, p.description, pp.image " +
                         "FROM property p " +
                         "LEFT JOIN property_photos pp ON p.id = pp.property_id " +
                         "WHERE 1=1";

            if (city != null && !city.isEmpty()) {
                sql += " AND p.city=?";
            }

            PreparedStatement ps = con.prepareStatement(sql);
            if (city != null && !city.isEmpty()) {
                ps.setString(1, city);
            }

            ResultSet rs = ps.executeQuery();

            out.println("<html><head><title>Available Properties</title>");
            out.println("<style>");
            out.println("body { font-family: Arial, sans-serif; background: #f2f4f7; margin: 0; padding: 20px; text-align:center; }");
            out.println("h2 { color: #2c3e50; margin-bottom: 25px; }");
            out.println(".container { display: flex; flex-wrap: wrap; justify-content: center; gap: 20px; }");
            out.println(".card { background: #fff; border-radius: 10px; box-shadow: 0 4px 10px rgba(0,0,0,0.1); width: 270px; padding: 15px; text-align: left; transition: transform 0.2s ease; }");
            out.println(".card:hover { transform: scale(1.03); }");
            out.println(".card img { width: 100%; height: 180px; border-radius: 10px; object-fit: cover; }");
            out.println(".details { margin-top: 10px; }");
            out.println(".details h3 { margin: 5px 0; color: #34495e; }");
            out.println(".details p { margin: 3px 0; color: #555; font-size: 14px; }");
            out.println(".apply-btn { display: inline-block; background: #3498db; color: white; padding: 8px 14px; border-radius: 6px; text-decoration: none; font-weight: bold; margin-top: 10px; }");
            out.println(".apply-btn:hover { background: #217dbb; }");
            out.println("</style></head><body>");
            out.println("<h2>Available Properties</h2>");
            out.println("<div class='container'>");

            boolean anyResult = false;

            while (rs.next()) {
                anyResult = true;
                int propertyId = rs.getInt("id");
                String title = rs.getString("title");
                String location = rs.getString("location");
                String cityName = rs.getString("city");
                String propertyType = rs.getString("property_type");
                double rent = rs.getDouble("rent");
                String description = rs.getString("description");

                Blob imageBlob = rs.getBlob("image");
                String base64Image = "";
                if (imageBlob != null) {
                    byte[] imgBytes = imageBlob.getBytes(1, (int) imageBlob.length());
                    base64Image = Base64.getEncoder().encodeToString(imgBytes);
                }

                out.println("<div class='card'>");
                if (!base64Image.isEmpty()) {
                    out.println("<img src='data:image/jpeg;base64," + base64Image + "'/>");
                } else {
                    out.println("<div style='width:100%;height:180px;background:#eee;text-align:center;line-height:180px;border-radius:10px;'>No Image</div>");
                }

                out.println("<div class='details'>");
                out.println("<h3>" + title + "</h3>");
                out.println("<p><strong>Location:</strong> " + location + ", " + cityName + "</p>");
                out.println("<p><strong>Type:</strong> " + propertyType + "</p>");
                out.println("<p><strong>Rent:</strong> ₹" + rent + "</p>");
                out.println("<p>" + description + "</p>");
                out.println("<a class='apply-btn' href='/RentApplication/MyHTML/apply_property.html?property_id=" + propertyId + "'>Apply</a>");
                out.println("</div></div>");
            }

            out.println("</div>");

            if (!anyResult) {
                out.println("<p>No properties found for the specified city.</p>");
            }

            out.println("</body></html>");

        } catch (Exception e) {
            out.println("<h3 style='color:red;'>Error: " + e.getMessage() + "</h3>");
            e.printStackTrace(out);
        }
    }
}
