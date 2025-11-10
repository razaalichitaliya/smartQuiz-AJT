package pr_6;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

public class SubmitQuiz extends HttpServlet {

    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html;charset=UTF-8");
        try (PrintWriter out = response.getWriter()) {
            HttpSession session = request.getSession(false);
            String username = (session != null) ? (String) session.getAttribute("uname") : null;

            if (username == null) {
                out.println("<h2 class='text-red-600 font-semibold'>Please login first.</h2>");
                return;
            }

            String quizIdStr = request.getParameter("quizId");
            if (quizIdStr == null) {
                out.println("<h2 class='text-red-600 font-semibold'>Invalid Quiz submission.</h2>");
                return;
            }
            int quizId = Integer.parseInt(quizIdStr);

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

                    // Check if user already took this quiz
                    try (PreparedStatement psCheck = conn.prepareStatement("SELECT score FROM result WHERE user_id=? AND quiz_id=?")) {
                        psCheck.setInt(1, userId);
                        psCheck.setInt(2, quizId);
                        try (ResultSet rsCheck = psCheck.executeQuery()) {
                            if (rsCheck.next()) {
                                int prevScore = rsCheck.getInt("score");
                                // User already took quiz, display previous results
                                displayResult(out, conn, userId, quizId, prevScore, true);
                                return;
                            }
                        }
                    }

                    // Calculate score from submitted answers
                    String qQuery = "SELECT id, question_text FROM question WHERE quiz_id=?";
                    PreparedStatement psQuestions = conn.prepareStatement(qQuery);
                    psQuestions.setInt(1, quizId);
                    ResultSet rsQuestions = psQuestions.executeQuery();

                    int score = 0;
                    int totalQuestions = 0;

                    // To store user answers for detailed display
                    class Answer {
                        int questionId;
                        String questionText;
                        String userAnswer;
                        String correctAnswer;
                        boolean correct;
                    }

                    java.util.List<Answer> answers = new java.util.ArrayList<>();

                    while (rsQuestions.next()) {
                        int questionId = rsQuestions.getInt("id");
                        String questionText = rsQuestions.getString("question_text");
                        totalQuestions++;

                        String selectedOptionIdStr = request.getParameter("q_" + questionId);
                        String userAnswerText = "No answer selected";
                        String correctAnswerText = "";
                        boolean isCorrect = false;

                        // Fetch correct option text
                        try (PreparedStatement psCorrectOpt = conn.prepareStatement(
                                "SELECT option_text FROM option WHERE question_id=? AND is_correct=1")) {
                            psCorrectOpt.setInt(1, questionId);
                            try (ResultSet rsCorrect = psCorrectOpt.executeQuery()) {
                                if (rsCorrect.next()) {
                                    correctAnswerText = rsCorrect.getString("option_text");
                                }
                            }
                        }

                        if (selectedOptionIdStr != null) {
                            int selectedOptionId = Integer.parseInt(selectedOptionIdStr);
                            // Fetch user's selected option text and correctness
                            try (PreparedStatement psSelectedOpt = conn.prepareStatement(
                                    "SELECT option_text, is_correct FROM option WHERE id=?")) {
                                psSelectedOpt.setInt(1, selectedOptionId);
                                try (ResultSet rsSelected = psSelectedOpt.executeQuery()) {
                                    if (rsSelected.next()) {
                                        userAnswerText = rsSelected.getString("option_text");
                                        isCorrect = rsSelected.getBoolean("is_correct");
                                        if (isCorrect) {
                                            score++;
                                        }
                                    }
                                }
                            }
                        }

                        Answer ans = new Answer();
                        ans.questionId = questionId;
                        ans.questionText = questionText;
                        ans.userAnswer = userAnswerText;
                        ans.correctAnswer = correctAnswerText;
                        ans.correct = isCorrect;
                        answers.add(ans);
                    }

                    // Insert result into result table
                    String insertResult = "INSERT INTO result(user_id, quiz_id, score) VALUES (?, ?, ?)";
                    try (PreparedStatement psInsert = conn.prepareStatement(insertResult)) {
                        psInsert.setInt(1, userId);
                        psInsert.setInt(2, quizId);
                        psInsert.setInt(3, score);
                        psInsert.executeUpdate();
                    }

                    // Display detailed results
                    displayResult(out, answers, username, score, totalQuestions);
                }
            } catch (Exception e) {
                out.println("<h2 class='text-red-600 font-semibold'>Error processing quiz submission: " + e.getMessage() + "</h2>");
                e.printStackTrace(out);
            }
        }
    }

    // Display the result page with detailed question/answers summary
    private void displayResult(PrintWriter out, java.util.List<?> answers, String username, int score, int total) {
        out.println("<!DOCTYPE html>");
        out.println("<html lang='en'><head>");
        out.println("<meta charset='UTF-8'><meta name='viewport' content='width=device-width, initial-scale=1'>");
        out.println("<script src='https://cdn.tailwindcss.com'></script>");
        out.println("<title>Quiz Results</title></head><body class='bg-gray-100 p-6'>");

        out.println("<div class='max-w-4xl mx-auto bg-white p-6 rounded shadow'>");
        out.println("<h2 class='text-3xl font-bold mb-4 text-green-700'>Quiz Results for " + username + "</h2>");
        out.println("<p class='mb-6 text-lg'>Your Score: <span class='font-semibold text-blue-600'>" + score + "</span> out of " + total + "</p>");

        for (Object o : answers) {
            @SuppressWarnings("unchecked")
            var ans = (java.lang.Object) o;

            // Using reflection since inner class in method; alternatively, move Answer class outside for clarity

            try {
                java.lang.reflect.Field qText = ans.getClass().getDeclaredField("questionText");
                java.lang.reflect.Field uAns = ans.getClass().getDeclaredField("userAnswer");
                java.lang.reflect.Field cAns = ans.getClass().getDeclaredField("correctAnswer");
                java.lang.reflect.Field corr = ans.getClass().getDeclaredField("correct");

                qText.setAccessible(true);
                uAns.setAccessible(true);
                cAns.setAccessible(true);
                corr.setAccessible(true);

                out.println("<div class='mb-4 p-4 border rounded " + (corr.getBoolean(ans) ? "bg-green-50" : "bg-red-50") + "'>");
                out.println("<p class='font-semibold'>" + qText.get(ans) + "</p>");
                out.println("<p>Your Answer: <span class='" + (corr.getBoolean(ans) ? "text-green-700" : "text-red-700 font-bold") + "'>" + uAns.get(ans) + "</span></p>");
                if (!corr.getBoolean(ans)) {
                    out.println("<p>Correct Answer: <span class='text-green-700 font-bold'>" + cAns.get(ans) + "</span></p>");
                }
                out.println("</div>");

            } catch (Exception e) {
                // in case reflection fails, just ignore
            }
        }

        out.println("<a href='Welcome' class='inline-block mt-6 px-6 py-2 bg-blue-600 text-white rounded hover:bg-blue-700'>Back to Quizzes</a>");
        out.println("</div>");

        out.println("</body></html>");
    }

    // Overloaded method to display previous attempt
    private void displayResult(PrintWriter out, Connection conn, int userId, int quizId, int prevScore, boolean isRetry) throws SQLException {
        // Fetch questions and user's answers from options submitted before (can add a detailed history table later)
        // For simplicity display only score with message

        out.println("<!DOCTYPE html>");
        out.println("<html lang='en'><head>");
        out.println("<meta charset='UTF-8'><meta name='viewport' content='width=device-width, initial-scale=1'>");
        out.println("<script src='https://cdn.tailwindcss.com'></script>");
        out.println("<title>Quiz Results</title></head><body class='bg-gray-100 p-6'>");

        out.println("<div class='max-w-4xl mx-auto bg-white p-6 rounded shadow text-center'>");
        out.println("<h2 class='text-3xl font-bold mb-4 text-red-600'>You have already submitted this quiz.</h2>");
        out.println("<p class='text-lg mb-4'>Your previous score: <span class='font-semibold text-blue-600'>" + prevScore + "</span></p>");
        out.println("<a href='Welcome' class='inline-block mt-6 px-6 py-2 bg-blue-600 text-white rounded hover:bg-blue-700'>Back to Quizzes</a>");
        out.println("</div>");
        out.println("</body></html>");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processRequest(request, response);
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processRequest(request, response);
    }
}
