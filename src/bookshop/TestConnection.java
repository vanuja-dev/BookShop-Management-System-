package bookshop;

import bookshop.util.DatabaseConnection;
import java.sql.Connection;
import java.sql.SQLException;

public class TestConnection {

    public static void main(String[] args) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            System.out.println("SUCCESS: Connected to BookshopDB!");
        } catch (SQLException e) {
            System.out.println("FAILED to connect to the database.");
            System.out.println("Error message: " + e.getMessage());
        }
    }
}