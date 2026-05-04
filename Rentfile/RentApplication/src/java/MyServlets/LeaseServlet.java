package MyServlets;

import java.io.*;
import java.sql.*;
import jakarta.servlet.*;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.http.*;

@MultipartConfig
public class LeaseServlet extends HttpServlet {
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        resp.setContentType("text/html");
        PrintWriter out = resp.getWriter();

        int propertyId = Integer.parseInt(req.getParameter("property_id"));
        int ownerId = Integer.parseInt(req.getParameter("owner_id"));
        int tenantId = Integer.parseInt(req.getParameter("tenant_id"));
        Date startDate = Date.valueOf(req.getParameter("start_date"));
        Date endDate = Date.valueOf(req.getParameter("end_date"));
        Part leaseFile = req.getPart("lease_file");

        String leasePath = "";
        try {
            String uploadDir = getServletContext().getRealPath("/") + "uploads" + File.separator + "leases";
            new File(uploadDir).mkdirs();

            String fileName = System.currentTimeMillis() + "_" + leaseFile.getSubmittedFileName();
            File file = new File(uploadDir, fileName);
            leaseFile.write(file.getAbsolutePath());
            leasePath = "uploads/leases/" + fileName;

            try (Connection con = DBConnection.getConnection()) {
                PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO leases(property_id, owner_id, tenant_id, lease_path, start_date, end_date) VALUES(?,?,?,?,?,?)");
                ps.setInt(1, propertyId);
                ps.setInt(2, ownerId);
                ps.setInt(3, tenantId);
                ps.setString(4, leasePath);
                ps.setDate(5, startDate);
                ps.setDate(6, endDate);
                ps.executeUpdate();
            }

            out.println("<script>alert('Lease uploaded successfully!');window.location='owner_dashboard.html';</script>");
        } catch (Exception e) {
            e.printStackTrace(out);
            out.println("<p style='color:red;'>Error: " + e.getMessage() + "</p>");
        }
    }
}
