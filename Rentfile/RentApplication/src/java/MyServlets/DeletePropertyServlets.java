package MyServlets;

import MyServlets.DBConnection;
import java.io.*;
import java.sql.*;
import jakarta.servlet.*;
import jakarta.servlet.http.*;

public class DeletePropertyServlets extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        int id = Integer.parseInt(req.getParameter("id"));
        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement("DELETE FROM properties WHERE id=?");
            ps.setInt(1, id);
            ps.executeUpdate();
            resp.sendRedirect("viewProperties");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
