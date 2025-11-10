package pr_6;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

public class Welcome extends HttpServlet {

    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html;charset=UTF-8");

        HttpSession session = request.getSession(false);
        String username = (session != null) ? (String) session.getAttribute("uname") : null;

        try (PrintWriter out = response.getWriter()) {
            out.println("<!DOCTYPE html><html lang='en'><head>");
            out.println("<meta charset='UTF-8'><meta name='viewport' content='width=device-width, initial-scale=1'>");
            out.println("<script src='https://cdn.tailwindcss.com'></script>");
            out.println("<title>Welcome</title></head>");
            out.println("<body class='bg-gray-100 p-6'>");

            if (username == null) {
                out.println("<h2 class='text-red-600 font-bold'>Please login first.</h2></body></html>");
                return;
            }

out.println("<div class='flex justify-between items-center mb-6'>");
out.println("<h1 class='text-3xl font-bold'>Welcome, " + username + "!</h1>");
out.println("<div class='space-x-4'>");
out.println("<a href='UserResults' class='bg-blue-600 hover:bg-blue-700 text-white font-semibold py-2 px-4 rounded transition'>Results</a>");
out.println("<form action='LogoutServlet' method='post' class='inline'>");
out.println("<button type='submit' class='bg-red-600 hover:bg-red-700 text-white font-semibold py-2 px-4 rounded transition'>Logout</button>");
out.println("</form>");
out.println("</div>");
out.println("</div>");


            String dbURL = "jdbc:mysql://localhost:3307/smartQuiz";
            String dbUser = "root";
            String dbPassword = "";

            try {
                Class.forName("com.mysql.cj.jdbc.Driver");
                try (Connection conn = DriverManager.getConnection(dbURL, dbUser, dbPassword)) {

                    String quizQuery = "SELECT id, name FROM quiz";
                    try (PreparedStatement psQ = conn.prepareStatement(quizQuery);
                         ResultSet rsQ = psQ.executeQuery()) {

                        out.println("<div class='space-y-4'>");

                        // Get user id from username once to check quiz attempt
                        int userId = -1;
                        try (PreparedStatement psUser = conn.prepareStatement("SELECT id FROM users WHERE username=?")) {
                            psUser.setString(1, username);
                            try (ResultSet rsUsr = psUser.executeQuery()) {
                                if (rsUsr.next()) {
                                    userId = rsUsr.getInt("id");
                                }
                            }
                        }

                        while (rsQ.next()) {
                            int qId = rsQ.getInt("id");
                            String qName = rsQ.getString("name");

                            out.println("<div class='border rounded bg-white shadow p-4'>");
                            out.println("<button onclick=\"toggle('quiz" + qId + "')\" class='w-full text-left font-semibold text-lg'>" + qName + "</button>");

                            // Check if user already took the quiz
                            boolean quizDone = false;
                            if (userId != -1) {
                                String checkQuery = "SELECT 1 FROM result WHERE user_id=? AND quiz_id=?";
                                try (PreparedStatement psChk = conn.prepareStatement(checkQuery)) {
                                    psChk.setInt(1, userId);
                                    psChk.setInt(2, qId);
                                    try (ResultSet rsChk = psChk.executeQuery()) {
                                        quizDone = rsChk.next();
                                    }
                                }
                            }

                            out.println("<div id='quiz" + qId + "' class='hidden mt-3'>");

                            if (quizDone) {
                                out.println("<p class='text-red-600 font-semibold'>You have already completed this quiz.</p>");
                            } else {
                                // Not done, show quiz questions and options
                                String qQues = "SELECT id, question_text FROM question WHERE quiz_id=?";
                                try (PreparedStatement psQues = conn.prepareStatement(qQues)) {
                                    psQues.setInt(1, qId);
                                    try (ResultSet rsQues = psQues.executeQuery()) {
                                        out.println("<form action='SubmitQuiz' method='post'>");
                                        out.println("<input type='hidden' name='quizId' value='" + qId + "'>");
                                        int qNum = 1;
                                        while (rsQues.next()) {
                                            int quesId = rsQues.getInt("id");
                                            String quesText = rsQues.getString("question_text");

                                            out.println("<div class='mb-6 p-4 border rounded shadow-sm bg-gray-50'>");
                                            out.println("<p class='font-semibold mb-2'>" + qNum + ". " + quesText + "</p>");

                                            // Fetch options with prettier UI
                                            String optQuery = "SELECT id, option_text FROM option WHERE question_id=?";
                                            try (PreparedStatement psOpt = conn.prepareStatement(optQuery)) {
                                                psOpt.setInt(1, quesId);
                                                try (ResultSet rsOpt = psOpt.executeQuery()) {
                                                    while (rsOpt.next()) {
                                                        int optId = rsOpt.getInt("id");
                                                        String optText = rsOpt.getString("option_text");

                                                        out.println("<label class='block cursor-pointer mb-1'>");
                                                        out.println("<input type='radio' name='q_" + quesId + "' value='" + optId + "' required class='mr-2 accent-blue-600' />");
                                                        out.println("<span class='text-gray-800'>" + optText + "</span>");
                                                        out.println("</label>");
                                                    }
                                                }
                                            }
                                            out.println("</div>");
                                            qNum++;
                                        }
                                        out.println("<button type='submit' class='bg-blue-600 hover:bg-blue-700 transition text-white font-bold py-2 px-6 rounded'>Submit Quiz</button>");
                                        out.println("</form>");
                                    }
                                }
                            }
                            out.println("</div>"); // end collapsible
                            out.println("</div>"); // end quiz container
                        }
                        out.println("</div>"); // end space-y
                    }
                }
            } catch (Exception e) {
                out.println("<p class='text-red-600'>Error: " + e.getMessage() + "</p>");
            }

            // Toggle script for collapsibles
            out.println("<script>");
            out.println("function toggle(id) {");
            out.println("var el = document.getElementById(id);");
            out.println("if(el.classList.contains('hidden')) { el.classList.remove('hidden'); } else { el.classList.add('hidden'); }");
            out.println("}");
            out.println("</script>");

            out.println("</body></html>");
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
