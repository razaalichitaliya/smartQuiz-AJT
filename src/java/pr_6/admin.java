package pr_6;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class admin extends HttpServlet {

    private final String dbURL = "jdbc:mysql://localhost:3307/smartQuiz";
    private final String dbUser = "root";
    private final String dbPassword = "";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processPage(request, response, "");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // Handle adding new quiz + questions
        String message = "";
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            try (Connection conn = DriverManager.getConnection(dbURL, dbUser, dbPassword)) {
                String quizName = request.getParameter("quiz_name");
                if (quizName != null && !quizName.trim().isEmpty()) {
                    // Insert new quiz
                    PreparedStatement psQuiz = conn.prepareStatement(
                            "INSERT INTO quiz (name) VALUES (?)", Statement.RETURN_GENERATED_KEYS);
                    psQuiz.setString(1, quizName);
                    psQuiz.executeUpdate();
                    ResultSet rs = psQuiz.getGeneratedKeys();
                    int quizId = 0;
                    if (rs.next()) quizId = rs.getInt(1);

                    // Insert up to 10 questions
                    for (int i = 1; i <= 10; i++) {
                        String qText = request.getParameter("question_" + i);
                        if (qText == null || qText.trim().isEmpty()) continue;

                        PreparedStatement psQ = conn.prepareStatement(
                                "INSERT INTO question (quiz_id, question_text) VALUES (?, ?)",
                                Statement.RETURN_GENERATED_KEYS);
                        psQ.setInt(1, quizId);
                        psQ.setString(2, qText);
                        psQ.executeUpdate();
                        ResultSet rsQ = psQ.getGeneratedKeys();
                        int questionId = 0;
                        if (rsQ.next()) questionId = rsQ.getInt(1);

                        // Four options per question
                        for (int o = 1; o <= 4; o++) {
                            String optText = request.getParameter("q" + i + "_option_" + o);
                            String correct = request.getParameter("q" + i + "_correct");
                            boolean isCorrect = (correct != null && correct.equals("opt" + o));

                            if (optText != null && !optText.trim().isEmpty()) {
                                PreparedStatement psOpt = conn.prepareStatement(
                                        "INSERT INTO option (question_id, option_text, is_correct) VALUES (?, ?, ?)");
                                psOpt.setInt(1, questionId);
                                psOpt.setString(2, optText);
                                psOpt.setBoolean(3, isCorrect);
                                psOpt.executeUpdate();
                            }
                        }
                    }
                    message = "✅ Quiz '" + quizName + "' added successfully!";
                } else {
                    message = "⚠️ Please enter a quiz name.";
                }
            }
        } catch (Exception e) {
            message = "❌ Error: " + e.getMessage();
            e.printStackTrace();
        }

        processPage(request, response, message);
    }

    private void processPage(HttpServletRequest request, HttpServletResponse response, String message)
            throws IOException {
        response.setContentType("text/html;charset=UTF-8");

        try (PrintWriter out = response.getWriter()) {
            out.println("<!DOCTYPE html>");
            out.println("<html lang='en'>");
            out.println("<head>");
            out.println("<meta charset='UTF-8'>");
            out.println("<meta name='viewport' content='width=device-width, initial-scale=1.0'>");
            out.println("<title>Admin Panel - SmartQuiz</title>");
            out.println("<script src='https://cdn.tailwindcss.com'></script>");
            out.println("<script>");
            out.println("function toggleForm() { document.getElementById('quizForm').classList.toggle('hidden'); }");
            out.println("</script>");
            out.println("</head>");
            out.println("<body class='bg-gray-100 text-gray-800 min-h-screen py-10'>");

            out.println("<div class='max-w-5xl mx-auto'>");
out.println("<div class='flex justify-between items-center mb-6'>");

// Left side: Admin Panel title
out.println("<h1 class='text-4xl font-bold text-blue-700'>Admin - Manage Quizzes</h1>");

// Right side buttons group
out.println("<div class='space-x-4'>");

// Results button
out.println("<a href='AdminResults' class='bg-blue-600 hover:bg-blue-700 text-white font-semibold py-2 px-4 rounded transition'>Results</a>");

// Logout button - form with POST to LogoutServlet that invalidates session and redirects
out.println("<form action='LogoutServlet' method='post' class='inline'>");
out.println("<button type='submit' class='bg-red-600 hover:bg-red-700 text-white font-semibold py-2 px-4 rounded transition'>Logout</button>");
out.println("</form>");

out.println("</div>");
out.println("</div>");

            // Show message
            if (!message.isEmpty()) {
                out.println("<p class='text-center mb-6 text-lg'>" + message + "</p>");
            }

            // Button to toggle form
            out.println("<div class='text-center mb-8'>");
            out.println("<button onclick='toggleForm()' class='px-6 py-2 bg-blue-600 text-white rounded-lg hover:bg-blue-700 transition'>Add New Quiz</button>");
            out.println("</div>");

            // Add Quiz Form (hidden by default)
out.println("<form id='quizForm' method='post' class='hidden bg-white shadow-lg rounded-2xl p-6 mb-10'>");
            out.println("<label class='block mb-3 font-semibold'>Quiz Name:</label>");
            out.println("<input type='text' name='quiz_name' required class='border rounded-lg p-2 w-full mb-6' placeholder='Enter quiz title'>");

            // Generate 10 question fields dynamically
            for (int i = 1; i <= 10; i++) {
                out.println("<div class='mb-8 border-b pb-4'>");
                out.println("<h2 class='text-xl font-bold text-blue-600 mb-3'>Question " + i + "</h2>");
                out.println("<input type='text' name='question_" + i + "' class='border rounded-lg p-2 w-full mb-3' placeholder='Enter question text'>");

                // Four options
                for (int o = 1; o <= 4; o++) {
                    out.println("<div class='flex items-center mb-2'>");
                    out.println("<input type='radio' name='q" + i + "_correct' value='opt" + o + "' class='mr-2'>");
                    out.println("<input type='text' name='q" + i + "_option_" + o + "' class='border rounded-lg p-2 w-full' placeholder='Option " + o + "'>");
                    out.println("</div>");
                }
                out.println("</div>");
            }

            out.println("<div class='text-center'>");
            out.println("<button type='submit' class='px-6 py-2 bg-green-600 text-white rounded-lg hover:bg-green-700 transition'>Save Quiz</button>");
            out.println("</div>");
            out.println("</form>");

            // Display Existing Quizzes
            out.println("<h2 class='text-2xl font-bold text-blue-700 mb-4'>Available Quizzes</h2>");
            try {
                Class.forName("com.mysql.cj.jdbc.Driver");
                try (Connection conn = DriverManager.getConnection(dbURL, dbUser, dbPassword);
                     Statement stmt = conn.createStatement();
                     ResultSet rs = stmt.executeQuery("SELECT id, name FROM quiz")) {

                    out.println("<div class='grid gap-4'>");
                    while (rs.next()) {
                        int id = rs.getInt("id");
                        String name = rs.getString("name");

                        out.println("<a href='QuizQuestions?id=" + id + "' " +
                                "class='block p-5 bg-white rounded-2xl shadow-md hover:shadow-lg hover:bg-blue-50 transition transform hover:-translate-y-1'>");
                        out.println("<div class='flex justify-between items-center'>");
                        out.println("<span class='text-lg font-semibold text-gray-800'>" + name + "</span>");
                        out.println("<span class='text-sm text-blue-600 font-medium'>View Questions →</span>");
                        out.println("</div>");
                        out.println("</a>");
                    }
                    out.println("</div>");
                }
            } catch (Exception e) {
                out.println("<p class='text-red-500 mt-4'>Error retrieving quizzes: " + e.getMessage() + "</p>");
            }

            out.println("</div>");
            out.println("</body>");
            out.println("</html>");
        }
    }

    @Override
    public String getServletInfo() {
        return "Admin panel for managing quizzes with Tailwind CSS";
    }
}
