import java.sql.*;

public class FTM {
    public static void main(String[] args) {
        // Load the PostgreSQL driver class (can be omitted in Modern SQL)
        // Class.forName("org.postgresql.Driver");

        // Connect to PostgreSQL
        String url = "jdbc:postgresql://localhost:5432/ftm";
        String user = "cdylpp";
        String password = "123456";
        try (Connection conn = DriverManager.getConnection(url, user, password)) {
            // TODO: Drop and recreate tables
            // TODO: Compute transitive closure
            System.out.println("Successfully connected to " + conn.toString());
        } catch (SQLException e) {
            System.err.println("Database Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}