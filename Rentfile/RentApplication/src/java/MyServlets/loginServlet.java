package MyServlets;

import java.io.*;
import java.sql.*;
import jakarta.servlet.*;
import jakarta.servlet.http.*;

public class loginServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();

        String username = request.getParameter("username");
        String password = request.getParameter("password");

        if (username == null || password == null || username.isEmpty() || password.isEmpty()) {
            out.println("<h3>Error: All fields are required!</h3>");
            return;
        }

        try (Connection conn = DBConnection.getConnection()) {

            String sql = "SELECT user_code, role FROM users WHERE username = ? AND password = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, username);
                ps.setString(2, password);

                ResultSet rs = ps.executeQuery();

                if (rs.next()) {
                    String role = rs.getString("role");
                    String userCode = rs.getString("user_code");

                    // Create session
                    HttpSession session = request.getSession();
                    session.setAttribute("username", username);
                    session.setAttribute("role", role);
                    session.setAttribute("user_code", userCode);

                    // Redirect based on role
                    switch (role.toLowerCase()) {
                        case "owner":
                            response.sendRedirect(request.getContextPath() + "/MyHTML/Owner_dashboard.html");
                            break;
                        case "tenant":
                            response.sendRedirect(request.getContextPath() + "/MyHTML/tenant_dashboard.html");
                            break;
                        case "broker":
                            response.sendRedirect(request.getContextPath() + "/MyHTML/Broker_dashboard.html");
                            break;
                        default:
                            // Unknown role, redirect to home or show error
                            out.println("<h3>Error: Unknown role!</h3>");
                            break;
                    }

                } else {
                    out.println("<h3>Invalid username or password!</h3>");
                }
            }

        } catch (Exception e) {
            e.printStackTrace(out);
        }
    }
}
