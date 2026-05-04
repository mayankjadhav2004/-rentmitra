package MyServlets;

import java.io.IOException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/google")
public class Redirect extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.sendRedirect("https://www.google.com/maps/place/Shree+Chintaharan+Ganesh+Mandir+(Alkapuri+Dewas)/@22.9675431,76.0378183,17z/data=!3m1!4b1!4m6!3m5!1s0x3963179e09bd8ba3:0xa55b9bc232d9409f!8m2!3d22.9675382!4d76.0403986!16s%2Fg%2F1tkrk60s?entry=ttu&g_ep=EgoyMDI1MTIwOS4wIKXMDSoASAFQAw%3D%3D");
    }
}
