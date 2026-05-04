package MyServlets;

import MyServlets.DBConnection;
import java.io.*;
import java.sql.*;
import jakarta.servlet.*;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.http.*;

@MultipartConfig
public class EditPropertyServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        int id = Integer.parseInt(req.getParameter("id"));
        resp.setContentType("text/html");
        PrintWriter out = resp.getWriter();
        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement("SELECT * FROM properties WHERE id=?");
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                out.println("<html><head><title>Edit Property</title><link rel='stylesheet' href='style.css'></head><body>");
                out.println("<h2>Edit Property</h2>");
                out.println("<form action='editProperty' method='post' enctype='multipart/form-data'>");
                out.println("<input type='hidden' name='id' value='" + id + "'>");
                out.println("Title: <input type='text' name='title' value='" + rs.getString("title") + "' required><br>");
                out.println("Location: <input type='text' name='location' value='" + rs.getString("location") + "' required><br>");
                out.println("City: <input type='text' name='city' value='" + rs.getString("city") + "' required><br>");
                out.println("Type: <input type='text' name='property_type' value='" + rs.getString("property_type") + "'><br>");
                out.println("Rent: <input type='number' step='0.01' name='rent' value='" + rs.getDouble("rent") + "'><br>");
                out.println("Description:<br><textarea name='description'>" + rs.getString("description") + "</textarea><br>");
                out.println("Change Main Photo: <input type='file' name='main_photo'><br>");
                out.println("<button type='submit'>Update</button></form></body></html>");
            } else {
                out.println("<h3>No property found.</h3>");
            }
        } catch (Exception e) {
            e.printStackTrace(out);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        int id = Integer.parseInt(req.getParameter("id"));
        String title = req.getParameter("title");
        String location = req.getParameter("location");
        String city = req.getParameter("city");
        String type = req.getParameter("property_type");
        double rent = Double.parseDouble(req.getParameter("rent"));
        String desc = req.getParameter("description");

        Part photo = req.getPart("main_photo");
        String dbPath = null;
        if (photo != null && photo.getSize() > 0) {
            String fname = System.currentTimeMillis() + "_" + photo.getSubmittedFileName();
            String path = getServletContext().getRealPath("/") + "uploads";
            new File(path).mkdirs();
            photo.write(path + File.separator + fname);
            dbPath = "uploads/" + fname;
        }

        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement ps;
            if (dbPath != null) {
                ps = con.prepareStatement("UPDATE properties SET title=?,location=?,city=?,property_type=?,rent=?,description=?,main_photo=? WHERE id=?");
                ps.setString(7, dbPath);
                ps.setInt(8, id);
            } else {
                ps = con.prepareStatement("UPDATE properties SET title=?,location=?,city=?,property_type=?,rent=?,description=? WHERE id=?");
                ps.setInt(7, id);
            }
            ps.setString(1, title);
            ps.setString(2, location);
            ps.setString(3, city);
            ps.setString(4, type);
            ps.setDouble(5, rent);
            ps.setString(6, desc);
            ps.executeUpdate();

            resp.sendRedirect("viewProperties");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
