package pr_6;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.io.PrintWriter;

public class Login extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html;charset=UTF-8");

        try (PrintWriter out = response.getWriter()) {
            String u = request.getParameter("username");
            String p = request.getParameter("password");

            System.out.println("Username: " + u);
            System.out.println("Password: " + p);

            // Validate empty inputs
            if (u == null || p == null || u.trim().isEmpty() || p.trim().isEmpty()) {
                out.println("<p style='color:red; text-align:center;'>Please enter both username and password</p>");
                request.getRequestDispatcher("index.html").include(request, response);
                return;
            }

            u = u.trim();
            p = p.trim();

            // ✅ Check for admin credentials first
            if ("admin123".equals(u) && "adminpasses".equals(p)) {
                System.out.println("Admin login detected!");
                response.sendRedirect("admin");
                return;
            }

            // ✅ Now check the database for normal users
            boolean validUser = Validateinput.checkUser(u, p);
            System.out.println("Database validation result: " + validUser);

            if (validUser) {
                HttpSession session = request.getSession();
                session.setAttribute("uname", u);
                System.out.println("User " + u + " logged in successfully. Redirecting to Welcome...");
                // 🔁 Changed forward() → sendRedirect()
                response.sendRedirect("Welcome");
            } else {
                out.println("<p style='color:red; text-align:center;'>Incorrect username or password</p>");
                request.getRequestDispatcher("index.html").include(request, response);
            }
        }
    }
}
