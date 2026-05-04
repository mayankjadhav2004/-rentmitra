package MYServlets;

import MyServlets.DBConnection;
import java.io.*;
import java.sql.*;
import jakarta.servlet.*;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.http.*;

@MultipartConfig
public class MaintainanceServlets extends HttpServlet {
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        int propertyId = Integer.parseInt(req.getParameter("property_id"));
        int tenantId = Integer.parseInt(req.getParameter("tenant_id"));
        String requestType = req.getParameter("request_type");
        String description = req.getParameter("description");

        Part photo = req.getPart("photo");
        String dbPath = null;
        if (photo != null && photo.getSize() > 0) {
            String fname = System.currentTimeMillis() + "_" + photo.getSubmittedFileName();
            String uploadPath = getServletContext().getRealPath("/") + "uploads/maintenance";
            new File(uploadPath).mkdirs();
            photo.write(uploadPath + File.separator + fname);
            dbPath = "uploads/maintenance/" + fname;
        }

        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement(
                "INSERT INTO maintenance(property_id,tenant_id,request_type,description,photo_path,status) VALUES(?,?,?,?,?,?)");
            ps.setInt(1, propertyId);
            ps.setInt(2, tenantId);
            ps.setString(3, requestType);
            ps.setString(4, description);
            ps.setString(5, dbPath);
            ps.setString(6, "OPEN");
            ps.executeUpdate();
            resp.sendRedirect("tenant_dashboard.html");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
