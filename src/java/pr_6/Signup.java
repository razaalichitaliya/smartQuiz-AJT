package pr_6;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class Signup extends HttpServlet {

    private final String dbURL = "jdbc:mysql://localhost:3307/smartQuiz";
    private final String dbUser = "root";
    private final String dbPassword = "";

    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        response.setContentType("text/html;charset=UTF-8");

        try (PrintWriter out = response.getWriter()) {
            String email = request.getParameter("email");
            String username = request.getParameter("username");
            String password = request.getParameter("password");

            out.println("<!DOCTYPE html>");
            out.println("<html lang='en'>");
            out.println("<head>");
            out.println("<meta charset='UTF-8'>");
            out.println("<meta name='viewport' content='width=device-width, initial-scale=1'>");
            out.println("<script src='https://cdn.tailwindcss.com'></script>");
            out.println("<title>Signup</title>");
            out.println("</head>");
            out.println("<body class='bg-gray-100 flex items-center justify-center h-screen'>");
            out.println("<div class='bg-white p-8 rounded shadow-md w-full max-w-md'>");

            // Basic validation
            if (email == null || email.isEmpty() || username == null || username.isEmpty() || password == null || password.isEmpty()) {
                out.println("<p class='text-red-600 font-semibold mb-4'>All fields are required.</p>");
                out.println("<a href='signup.html' class='text-blue-600 hover:underline'>Try again</a>");
                out.println("</div></body></html>");
                return;
            }

            try {
                Class.forName("com.mysql.cj.jdbc.Driver");
                try (Connection conn = DriverManager.getConnection(dbURL, dbUser, dbPassword)) {
                    // Insert user into DB
                    String sql = "INSERT INTO users(email, username, password) VALUES (?, ?, ?)";
                    try (PreparedStatement ps = conn.prepareStatement(sql)) {
                        ps.setString(1, email);
                        ps.setString(2, username);
                        ps.setString(3, password); // Note: For better security, hash passwords before storing
                        ps.executeUpdate();

                        out.println("<h2 class='text-green-600 font-bold mb-4'>Signup successful!</h2>");
                        out.println("<a href='index.html' class='text-blue-600 hover:underline'>Go to Login</a>");
                    }
                }
            } catch (Exception e) {
                out.println("<p class='text-red-600 font-semibold'>Error during signup: " + e.getMessage() + "</p>");
                out.println("<a href='signup.html' class='text-blue-600 hover:underline'>Try again</a>");
            }

            out.println("</div>");
            out.println("</body>");
            out.println("</html>");
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processRequest(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processRequest(request, response);
    }
    
    @Override
    public String getServletInfo() {
        return "User Signup Servlet";
    }
}
