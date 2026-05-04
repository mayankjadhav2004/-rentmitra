package MyServlets;

import java.io.*;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.sql.*;

public class AddPropertyServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();

        try (Connection conn = DBConnection.getConnection()) {

            // Get form data
            String ownerCode = request.getParameter("owner_code");
            String title = request.getParameter("title");
            String location = request.getParameter("location");
            String city = request.getParameter("city");
            String propertyType = request.getParameter("property_type");
            String description = request.getParameter("description");

            double rent = 0;
            if (request.getParameter("rent") != null && !request.getParameter("rent").isEmpty()) {
                rent = Double.parseDouble(request.getParameter("rent"));
            }

            double priceToSell = 0;
            if (request.getParameter("price_to_sell") != null && !request.getParameter("price_to_sell").isEmpty()) {
                priceToSell = Double.parseDouble(request.getParameter("price_to_sell"));
            }

            String availableFrom = request.getParameter("available_from");
            String availableTo = request.getParameter("available_to");

            // SQL insert query
            String sql = "INSERT INTO property (owner_code, title, location, city, property_type, rent, " +
                         "price_to_sell, available_from, available_to, description) " +
                         "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

            try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, ownerCode);
                ps.setString(2, title);
                ps.setString(3, location);
                ps.setString(4, city);
                ps.setString(5, propertyType);
                ps.setDouble(6, rent);
                ps.setDouble(7, priceToSell);
                ps.setDate(8, java.sql.Date.valueOf(availableFrom));
                ps.setDate(9, java.sql.Date.valueOf(availableTo));
                ps.setString(10, description);

                int row = ps.executeUpdate();

                if (row > 0) {
                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (rs.next()) {
                            int propertyId = rs.getInt(1);
                            out.println("<h3>✅ Property added successfully!</h3>");
                            out.println("<p>Generated Property ID (PID): <b>" + propertyId + "</b></p>");
                        }
                    }
                } else {
                    out.println("<h3>❌ Error: Failed to add property.</h3>");
                }
            }

        } catch (Exception e) {
            e.printStackTrace(out);
        }
    }
}
