package pr_6;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class QuizQuestions extends HttpServlet {

    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");

        String dbURL = "jdbc:mysql://localhost:3307/smartQuiz";
        String dbUser = "root"; // update if needed
        String dbPassword = ""; // update if needed

        String quizIdParam = request.getParameter("id");
        int quizId = 0;

        try (PrintWriter out = response.getWriter()) {
            out.println("<!DOCTYPE html>");
            out.println("<html lang='en'>");
            out.println("<head>");
            out.println("<meta charset='UTF-8'>");
            out.println("<meta name='viewport' content='width=device-width, initial-scale=1.0'>");
            out.println("<title>Quiz Questions</title>");
            out.println("<script src='https://cdn.tailwindcss.com'></script>");
            out.println("</head>");
            out.println("<body class='bg-gray-50 min-h-screen flex flex-col items-center py-10 text-gray-800'>");

            if (quizIdParam == null || quizIdParam.isEmpty()) {
                out.println("<p class='text-red-500 text-lg'>Quiz ID is missing!</p>");
                out.println("</body></html>");
                return;
            }

            try {
                quizId = Integer.parseInt(quizIdParam);
            } catch (NumberFormatException e) {
                out.println("<p class='text-red-500 text-lg'>Invalid quiz ID.</p>");
                out.println("</body></html>");
                return;
            }

            try {
                Class.forName("com.mysql.cj.jdbc.Driver");

                try (Connection conn = DriverManager.getConnection(dbURL, dbUser, dbPassword)) {
                    // Get quiz name
                    String quizName = "";
                    try (PreparedStatement psQuiz = conn.prepareStatement("SELECT name FROM quiz WHERE id = ?")) {
                        psQuiz.setInt(1, quizId);
                        try (ResultSet rsQuiz = psQuiz.executeQuery()) {
                            if (rsQuiz.next()) {
                                quizName = rsQuiz.getString("name");
                            } else {
                                out.println("<p class='text-red-500 text-lg'>Quiz not found.</p>");
                                out.println("</body></html>");
                                return;
                            }
                        }
                    }

                    out.println("<div class='w-full max-w-3xl bg-white shadow-lg rounded-2xl p-8'>");
                    out.println("<h1 class='text-3xl font-bold text-blue-700 mb-6 text-center'>Quiz: " + quizName + "</h1>");

                    // Get questions
                    String qQuery = "SELECT id, question_text FROM question WHERE quiz_id = ?";
                    try (PreparedStatement psQ = conn.prepareStatement(qQuery)) {
                        psQ.setInt(1, quizId);
                        try (ResultSet rsQ = psQ.executeQuery()) {
                            int qNum = 1;
                            boolean hasQuestions = false;

                            while (rsQ.next()) {
                                hasQuestions = true;
                                int questionId = rsQ.getInt("id");
                                String questionText = rsQ.getString("question_text");

                                out.println("<div class='mb-6 border-b border-gray-200 pb-4'>");
                                out.println("<h2 class='text-xl font-semibold mb-3'>" + qNum + ". " + questionText + "</h2>");

                                // Fetch options for this question
                                String oQuery = "SELECT option_text, is_correct FROM option WHERE question_id = ?";
                                try (PreparedStatement psO = conn.prepareStatement(oQuery)) {
                                    psO.setInt(1, questionId);
                                    try (ResultSet rsO = psO.executeQuery()) {
                                        out.println("<ul class='space-y-2'>");
                                        while (rsO.next()) {
                                            String optionText = rsO.getString("option_text");
                                            boolean isCorrect = rsO.getBoolean("is_correct");
                                            out.println("<li class='p-3 rounded-lg border hover:bg-blue-50 transition flex justify-between items-center'>" +
                                                    "<span>" + optionText + "</span>" +
                                                    (isCorrect ? "<span class='text-green-600 font-medium'>✔</span>" : "") +
                                                    "</li>");
                                        }
                                        out.println("</ul>");
                                    }
                                }

                                out.println("</div>");
                                qNum++;
                            }

                            if (!hasQuestions) {
                                out.println("<p class='text-gray-500 italic text-center'>No questions found for this quiz.</p>");
                            }
                        }
                    }

                    out.println("<div class='mt-8 text-center'>");
                    out.println("<a href='admin' class='inline-block px-5 py-2 bg-blue-600 text-white rounded-lg hover:bg-blue-700 transition'>Back to Quizzes</a>");
                    out.println("</div>");
                    out.println("</div>");
                }

            } catch (Exception e) {
                out.println("<p class='text-red-500 text-lg mt-5'>Error loading quiz: " + e.getMessage() + "</p>");
                e.printStackTrace(out);
            }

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
        return "Displays quiz questions and options using Tailwind CSS";
    }
}
