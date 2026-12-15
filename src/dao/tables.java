package dao;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import javax.swing.JOptionPane;

public class tables {
    public static void initializeSchema() throws SQLException {
        String userTable = "CREATE TABLE IF NOT EXISTS user ("
                + "id INT AUTO_INCREMENT PRIMARY KEY,"
                + "name VARCHAR(200) NOT NULL,"
                + "email VARCHAR(200) NOT NULL UNIQUE,"
                + "mobileNumber VARCHAR(20),"
                + "address VARCHAR(200),"
                + "password VARCHAR(200) NOT NULL,"
                + "securityQuestion VARCHAR(200),"
                + "answer VARCHAR(200),"
                + "status VARCHAR(20) NOT NULL DEFAULT 'true')";
        try (Connection connection = ConnectionProvider.getCon()) {
            if (connection == null) {
                throw new SQLException("The database connection could not be established.");
            }
            try (Statement statement = connection.createStatement()) {
                statement.execute(userTable);
                statement.execute("ALTER TABLE user MODIFY mobileNumber VARCHAR(20)");
            }
        }
        billDao.initializeSchema();
    }

    public static void main(String[] args) {
        try {
            initializeSchema();
            JOptionPane.showMessageDialog(null, "Cafe database tables are ready.",
                    "Database setup", JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(null, "Unable to initialize the cafe database: " + ex.getMessage(),
                    "Database setup error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
