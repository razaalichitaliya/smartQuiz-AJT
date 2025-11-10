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

public class AdminResults extends HttpServlet {

    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html;charset=UTF-8");

        try (PrintWriter out = response.getWriter()) {

            String dbURL = "jdbc:mysql://localhost:3307/smartQuiz";
            String dbUser = "root";
            String dbPassword = "";

            try {
                Class.forName("com.mysql.cj.jdbc.Driver");
                try (Connection conn = DriverManager.getConnection(dbURL, dbUser, dbPassword)) {

                    // Query result joined with user and quiz info to display
                    String sql = "SELECT r.score, r.taken_on, u.username, q.name AS quiz_name " +
                                 "FROM result r " +
                                 "JOIN users u ON r.user_id = u.id " +
                                 "JOIN quiz q ON r.quiz_id = q.id " +
                                 "ORDER BY r.taken_on DESC";

                    try (PreparedStatement ps = conn.prepareStatement(sql);
                         ResultSet rs = ps.executeQuery()) {

                        out.println("<!DOCTYPE html>");
                        out.println("<html lang='en'>");
                        out.println("<head>");
                        out.println("<meta charset='UTF-8'>");
                        out.println("<meta name='viewport' content='width=device-width, initial-scale=1'>");
                        out.println("<script src='https://cdn.tailwindcss.com'></script>");
                        out.println("<title>Admin - Quiz Results</title>");
                        out.println("</head>");
                        out.println("<body class='bg-gray-100 p-6'>");

                        out.println("<div class='max-w-5xl mx-auto bg-white p-6 rounded shadow'>");
                        out.println("<h1 class='text-3xl font-bold mb-6 text-blue-700'>All User Quiz Results</h1>");

                        out.println("<table class='min-w-full border border-gray-300 table-auto'>");
                        out.println("<thead>");
                        out.println("<tr class='bg-gray-200'>");
                        out.println("<th class='border border-gray-300 px-4 py-2 text-left'>Username</th>");
                        out.println("<th class='border border-gray-300 px-4 py-2 text-left'>Quiz Name</th>");
                        out.println("<th class='border border-gray-300 px-4 py-2 text-center'>Score</th>");
                        out.println("<th class='border border-gray-300 px-4 py-2 text-left'>Taken On</th>");
                        out.println("</tr>");
                        out.println("</thead>");
                        out.println("<tbody>");

                        boolean found = false;
                        while (rs.next()) {
                            found = true;
                            String username = rs.getString("username");
                            String quizName = rs.getString("quiz_name");
                            int score = rs.getInt("score");
                            java.sql.Timestamp takenOn = rs.getTimestamp("taken_on");

                            out.println("<tr>");
                            out.println("<td class='border border-gray-300 px-4 py-2'>" + username + "</td>");
                            out.println("<td class='border border-gray-300 px-4 py-2'>" + quizName + "</td>");
                            out.println("<td class='border border-gray-300 px-4 py-2 text-center font-semibold'>" + score + "</td>");
                            out.println("<td class='border border-gray-300 px-4 py-2'>" + takenOn + "</td>");
                            out.println("</tr>");
                        }
                        if (!found) {
                            out.println("<tr><td colspan='4' class='text-center py-4'>No quiz results found.</td></tr>");
                        }

                        out.println("</tbody>");
                        out.println("</table>");

                        out.println("<div class='mt-6'>");
                        out.println("<a href='admin' class='inline-block px-6 py-2 bg-blue-600 text-white rounded hover:bg-blue-700 transition'>Back to Admin Panel</a>");
                        out.println("</div>");

                        out.println("</div>");
                        out.println("</body>");
                        out.println("</html>");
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

    @Override
    public String getServletInfo() {
        return "Admin Results Servlet - Displays all users' quiz results";
    }
}
