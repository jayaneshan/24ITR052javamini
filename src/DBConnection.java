import java.sql.Connection;
import java.sql.DriverManager;

public class DBConnection {
    private static final String URL = "jdbc:mysql://localhost:3306/blood_donation?useSSL=false&serverTimezone=UTC";
    private static final String USER = "root";
    private static final String PASS = "1234";  // CHANGE TO YOUR PASSWORD

    public static Connection getConnection() {
        try {
            Connection conn = DriverManager.getConnection(URL, USER, PASS);
            System.out.println("Connected to MySQL!");
            return conn;
        } catch (Exception e) {
            javax.swing.JOptionPane.showMessageDialog(null,
                "Database Error: " + e.getMessage() +
                "\n\nCheck:\n1. MySQL is running\n2. Password is correct\n3. Database 'blood_donation' exists");
            e.printStackTrace();
            return null;
        }
    }
}
