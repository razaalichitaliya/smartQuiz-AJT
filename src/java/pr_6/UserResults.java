package pr_6;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

public class UserResults extends HttpServlet {

    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html;charset=UTF-8");

        try (PrintWriter out = response.getWriter()) {

            HttpSession session = request.getSession(false);
            String username = (session != null) ? (String) session.getAttribute("uname") : null;

            if (username == null) {
                out.println("<h2 class='text-red-600 font-bold'>Please login first.</h2>");
                return;
            }

            String dbURL = "jdbc:mysql://localhost:3307/smartQuiz";
            String dbUser = "root";
            String dbPassword = "";

            try {
                Class.forName("com.mysql.cj.jdbc.Driver");
                try (Connection conn = DriverManager.getConnection(dbURL, dbUser, dbPassword)) {

                    // Get user id from username
                    int userId = -1;
                    try (PreparedStatement psUser = conn.prepareStatement("SELECT id FROM users WHERE username=?")) {
                        psUser.setString(1, username);
                        try (ResultSet rsUser = psUser.executeQuery()) {
                            if (rsUser.next()) {
                                userId = rsUser.getInt("id");
                            } else {
                                out.println("<h2>User not found.</h2>");
                                return;
                            }
                        }
                    }

                    // Query results joined with quiz names for this user
                    String resultQuery = "SELECT r.quiz_id, r.score, r.taken_on, q.name FROM result r " +
                            "JOIN quiz q ON r.quiz_id = q.id WHERE r.user_id = ? ORDER BY r.taken_on DESC";

                    try (PreparedStatement ps = conn.prepareStatement(resultQuery)) {
                        ps.setInt(1, userId);
                        try (ResultSet rs = ps.executeQuery()) {

                            out.println("<!DOCTYPE html>");
                            out.println("<html lang='en'>");
                            out.println("<head>");
                            out.println("<meta charset='UTF-8'>");
                            out.println("<meta name='viewport' content='width=device-width, initial-scale=1'>");
                            out.println("<script src='https://cdn.tailwindcss.com'></script>");
                            out.println("<title>Your Quiz Results</title>");
                            out.println("</head>");
                            out.println("<body class='bg-gray-100 p-6'>");

                            out.println("<div class='max-w-4xl mx-auto bg-white p-6 rounded shadow'>");
                            out.println("<h1 class='text-3xl font-bold mb-6'>Quiz Results for " + username + "</h1>");

                            out.println("<table class='min-w-full table-auto border-collapse border border-gray-300'>");
                            out.println("<thead>");
                            out.println("<tr class='bg-gray-200'>");
                            out.println("<th class='border border-gray-300 px-4 py-2'>Quiz Name</th>");
                            out.println("<th class='border border-gray-300 px-4 py-2'>Score</th>");
                            out.println("<th class='border border-gray-300 px-4 py-2'>Taken On</th>");
                            out.println("</tr>");
                            out.println("</thead>");
                            out.println("<tbody>");

                            boolean hasResults = false;
                            while (rs.next()) {
                                hasResults = true;
                                String quizName = rs.getString("name");
                                int score = rs.getInt("score");
                                java.sql.Timestamp takenOn = rs.getTimestamp("taken_on");

                                out.println("<tr>");
                                out.println("<td class='border border-gray-300 px-4 py-2'>" + quizName + "</td>");
                                out.println("<td class='border border-gray-300 px-4 py-2 text-center font-semibold'>" + score + "</td>");
                                out.println("<td class='border border-gray-300 px-4 py-2'>" + takenOn + "</td>");
                                out.println("</tr>");
                            }

                            if (!hasResults) {
                                out.println("<tr><td colspan='3' class='text-center py-4'>No quiz results found.</td></tr>");
                            }

                            out.println("</tbody>");
                            out.println("</table>");

                            out.println("<div class='mt-6'>");
                            out.println("<a href='Welcome' class='inline-block px-6 py-2 bg-blue-600 text-white rounded hover:bg-blue-700 transition'>Back to Quizzes</a>");
                            out.println("</div>");

                            out.println("</div>");
                            out.println("</body>");
                            out.println("</html>");
                        }
                    }

                }
            } catch (Exception e) {
                out.println("<p class='text-red-600 font-semibold'>Error loading results: " + e.getMessage() + "</p>");
                e.printStackTrace(out);
            }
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
}
