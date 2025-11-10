package pr_6;

import java.sql.*;

public class Validateinput {

    public static boolean checkUser(String u, String p) {
        boolean st = false;
        String sql = "SELECT * FROM users WHERE username=? AND password=?";

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");

            try (Connection con = DriverManager.getConnection(
                        "jdbc:mysql://localhost:3307/smartQuiz", "root", "");
                 PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, u.trim());
                ps.setString(2, p.trim());

                try (ResultSet rs = ps.executeQuery()) {
                    st = rs.next();
                }
            }

        } catch (ClassNotFoundException e) {
            System.out.println("MySQL Driver not found!");
            e.printStackTrace();
        } catch (SQLException e) {
            System.out.println("SQL Exception: " + e.getMessage());
            e.printStackTrace();
        }

        // Debug output to server console
        System.out.println("User check for username='" + u + "', result: " + st);
        return st;
    }
}
