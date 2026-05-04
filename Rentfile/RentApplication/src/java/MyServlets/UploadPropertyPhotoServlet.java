package MyServlets;

import java.io.*;
import jakarta.servlet.*;
import jakarta.servlet.annotation.MultipartConfig;

import jakarta.servlet.http.*;
import java.sql.*;


@MultipartConfig(maxFileSize = 16177215) // ~16MB
public class UploadPropertyPhotoServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();

        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            // Get the latest property ID from property table
            conn = DBConnection.getConnection();
            if (conn == null) {
                out.println("<h3>Error: Database connection failed!</h3>");
                return;
            }

            String sqlGetId = "SELECT id FROM property ORDER BY id DESC LIMIT 1";
            ps = conn.prepareStatement(sqlGetId);
            rs = ps.executeQuery();

            int property_id = 0;
            if (rs.next()) {
                property_id = rs.getInt("id");
            } else {
                out.println("<h3>Error: No property found in database!</h3>");
                return;
            }
            rs.close();
            ps.close();

            // Get uploaded file
            Part filePart = request.getPart("image");
            if (filePart == null || filePart.getSize() <= 0) {
                out.println("<h3>Error: No image selected!</h3>");
                return;
            }
            InputStream imageStream = filePart.getInputStream();

            // SQL Insert into property_photos
            String sqlInsert = "INSERT INTO property_photos (property_id, image) VALUES (?, ?)";
            ps = conn.prepareStatement(sqlInsert);
            ps.setInt(1, property_id);
            ps.setBlob(2, imageStream);

            int row = ps.executeUpdate();
            if (row > 0) {
                out.println("<h3>Image uploaded successfully for Property ID: " + property_id + "</h3>");
            } else {
                out.println("<h3>Error: Failed to upload image.</h3>");
            }

        } catch (Exception e) {
            e.printStackTrace(out);
        } finally {
            try { if (rs != null) rs.close(); } catch (Exception ignored) {}
            try { if (ps != null) ps.close(); } catch (Exception ignored) {}
            try { if (conn != null) conn.close(); } catch (Exception ignored) {}
        }
    }
}
