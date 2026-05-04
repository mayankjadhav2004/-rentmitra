package MyServlets;
import java.io.*;
import java.sql.*;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.util.Base64;

public class SearchPropertyServlet extends HttpServlet {
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException {
        res.setContentType("text/html");
        PrintWriter out = res.getWriter();

        String city = req.getParameter("city");
        String rentStr = req.getParameter("rent");

        try (Connection con = DBConnection.getConnection()) {

            String query = "SELECT p.id, p.title, p.location, p.city, p.rent, p.property_type, p.description, pp.image "
                         + "FROM property p "
                         + "LEFT JOIN property_photos pp ON p.id = pp.property_id WHERE 1=1";

            if (city != null && !city.isEmpty()) {
                query += " AND p.city = '" + city + "'";
            }
            if (rentStr != null && !rentStr.isEmpty()) {
                query += " AND p.rent <= " + rentStr;
            }

            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery(query);

            out.println("<html><head><style>");
            out.println("body{font-family:Arial;background:#e1f5fe;padding:20px;}");
            out.println(".card{background:white;padding:15px;margin:15px;border-radius:10px;"
                      + "box-shadow:0px 2px 8px rgba(0,0,0,0.2);display:inline-block;width:280px;vertical-align:top;}");
            out.println("img{border-radius:8px;width:100%;height:180px;object-fit:cover;}");
            out.println("</style></head><body>");
            out.println("<h2>Property Results</h2>");

            boolean found = false;
            while (rs.next()) {
                found = true;
                String title = rs.getString("title");
                String location = rs.getString("location");
                String propCity = rs.getString("city");
                double rent = rs.getDouble("rent");
                String type = rs.getString("property_type");
                String desc = rs.getString("description");
                byte[] imgBytes = rs.getBytes("image");

                String imgTag = "";
                if (imgBytes != null) {
                    String base64 = Base64.getEncoder().encodeToString(imgBytes);
                    imgTag = "<img src='data:image/jpeg;base64," + base64 + "' alt='Property Image'>";
                } else {
                    imgTag = "<img src='default.jpg' alt='No Image'>";
                }

                out.println("<div class='card'>" + imgTag
                    + "<h3>" + title + "</h3>"
                    + "<p><b>City:</b> " + propCity + "</p>"
                    + "<p><b>Location:</b> " + location + "</p>"
                    + "<p><b>Rent:</b> ₹" + rent + "</p>"
                    + "<p><b>Type:</b> " + type + "</p>"
                    + "<p>" + desc + "</p>"
                    + "</div>");
            }

            if (!found) {
                out.println("<p><b>No properties found for your search criteria.</b></p>");
            }

            out.println("</body></html>");
            rs.close();
            st.close();

        } catch (Exception e) {
            e.printStackTrace(out);
        }
    }
}
