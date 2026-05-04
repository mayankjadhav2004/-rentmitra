package MyServlets;

import java.io.*;
import java.sql.*;
import jakarta.servlet.*;
import jakarta.servlet.http.*;

public class OwnerIDServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();

        String usernameInput = request.getParameter("username");

        try (Connection conn = DBConnection.getConnection()) {

            // Exact match query
            String sql = "SELECT user_code, username FROM users WHERE username = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, usernameInput); // Exact match
                ResultSet rs = ps.executeQuery();

                out.println("<!DOCTYPE html>");
                out.println("<html>");
                out.println("<head>");
                out.println("<title>Search Results</title>");
                out.println("<style>");
                out.println("body { font-family: Arial, sans-serif; background-color: #f9f9f9; padding: 20px; }");
                out.println("h2 { color: #333; }");
                out.println("table { border-collapse: collapse; width: 40%; background-color: #fff; margin-top: 20px; }");
                out.println("th, td { border: 1px solid #ccc; padding: 10px; text-align: center; }");
                out.println("th { background-color: #007BFF; color: white; }");
                out.println("tr:nth-child(even) { background-color: #f2f2f2; }");
                out.println("tr:hover { background-color: #e0e0e0; }");
                out.println("</style>");
                out.println("</head>");
                out.println("<body>");
                out.println("<h2>Search Result for: '" + usernameInput + "'</h2>");
                out.println("<table>");
                out.println("<tr><th>User Code</th><th>Username</th></tr>");

                if (rs.next()) {
                    // Only exact match displayed
                    out.println("<tr>");
                    out.println("<td>" + rs.getString("user_code") + "</td>");
                    out.println("<td>" + rs.getString("username") + "</td>");
                    out.println("</tr>");
                } else {
                    out.println("<tr><td colspan='2'>No matching user found.</td></tr>");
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
