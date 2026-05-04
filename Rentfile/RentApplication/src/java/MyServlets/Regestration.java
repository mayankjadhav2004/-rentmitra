package MyServlets;

import java.io.*;
import java.sql.*;
import jakarta.servlet.*;
import jakarta.servlet.http.*;

public class Regestration extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();

        String username = request.getParameter("username");
        String password = request.getParameter("password");
        String role = request.getParameter("role"); // OWNER, TENANT, BROKER

        out.println("<html><head><title>Registration</title>");
        out.println("<style>");
        out.println("body {"
                + "font-family: 'Poppins', sans-serif;"
                + "background: url('/RentApplication/MyImages/Real-Estate-Property-Management-Software-A-Comprehensive-Building-Guide.jpg') no-repeat center center fixed;"
                + "background-size: cover;"
                + "margin: 0; padding: 0;"
                + "display: flex; justify-content: center; align-items: center;"
                + "height: 100vh; color: #fff;"
                + "}");
        out.println(".card {"
                + "background: rgba(0,0,0,0.65);"
                + "padding: 40px;"
                + "border-radius: 15px;"
                + "box-shadow: 0 4px 15px rgba(0,0,0,0.5);"
                + "text-align: center;"
                + "width: 400px;"
                + "}");
        out.println("h3 { color: #00e676; margin-bottom: 15px; }");
        out.println("p { font-size: 16px; color: #ddd; margin-bottom: 25px; }");
        out.println(".error { color: #ff5252; }");
        out.println("button {"
                + "background: linear-gradient(45deg, #00bfa5, #1de9b6);"
                + "border: none; color: white;"
                + "padding: 10px 25px;"
                + "font-size: 15px; border-radius: 25px;"
                + "cursor: pointer; transition: 0.3s;"
                + "}");
        out.println("button:hover {"
                + "background: linear-gradient(45deg, #1de9b6, #00bfa5);"
                + "transform: scale(1.05);"
                + "}");
        out.println("</style></head><body>");
        out.println("<div class='card'>");

        if (username == null || password == null || role == null ||
                username.isEmpty() || password.isEmpty() || role.isEmpty()) {
            out.println("<h3 class='error'>Error: All fields are required!</h3>");
            out.println("</div></body></html>");
            return;
        }

        try (Connection conn = DBConnection.getConnection()) {

            String userCode;
            if ("OWNER".equalsIgnoreCase(role)) {
                userCode = "OWN" + System.currentTimeMillis();
            } else if ("TENANT".equalsIgnoreCase(role)) {
                userCode = "TEN" + System.currentTimeMillis();
            } else if ("BROKER".equalsIgnoreCase(role)) {
                userCode = "BRO" + System.currentTimeMillis();
            } else {
                out.println("<h3 class='error'>Error: Invalid role!</h3>");
                out.println("</div></body></html>");
                return;
            }

            String sql = "INSERT INTO users (user_code, username, password, role) VALUES (?, ?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, userCode);
                ps.setString(2, username);
                ps.setString(3, password);
                ps.setString(4, role);

                int row = ps.executeUpdate();
                if (row > 0) {
                    out.println("<h3>Registration Successful!</h3>");
                    out.println("<p>Your " + role + " ID: <strong>" + userCode + "</strong></p>");
                    out.println("<form action='/RentApplication/MyHTML/LoginForm.html' method='get'>");
                    out.println("<button type='submit'>Go to Login</button>");
                    out.println("</form>");
                } else {
                    out.println("<h3 class='error'>Registration Failed!</h3>");
                }
            }

        } catch (SQLIntegrityConstraintViolationException e) {
            out.println("<h3 class='error'>Error: Username already exists!</h3>");
        } catch (Exception e) {
            out.println("<h3 class='error'>Server Error!</h3>");
            e.printStackTrace(out);
        }

        out.println("</div></body></html>");
    }
}
