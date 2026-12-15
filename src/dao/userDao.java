package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Locale;
import model.PasswordUtil;
import model.user;

public class userDao {
    public static void save(user account) throws SQLException {
        String query = "INSERT INTO user (name,email,mobileNumber,address,password,securityQuestion,answer,status) "
                + "VALUES (?,?,?,?,?,?,?,?)";
        try (Connection connection = getConnection();
                PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, account.getName());
            statement.setString(2, account.getEmail());
            statement.setString(3, account.getMobileNumber());
            statement.setString(4, account.getAddress());
            statement.setString(5, PasswordUtil.hash(account.getPassword()));
            statement.setString(6, account.getSecurityQuestion());
            statement.setString(7, PasswordUtil.hash(normalizeAnswer(account.getAnswer())));
            statement.setString(8, "true");
            statement.executeUpdate();
        }
    }

    public static user login(String email, String password) throws SQLException {
        String query = "SELECT password,status FROM user WHERE email=?";
        String storedPassword;
        String status;
        try (Connection connection = getConnection();
                PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, email);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    return null;
                }
                storedPassword = result.getString("password");
                status = result.getString("status");
            }
            if (!PasswordUtil.matches(password, storedPassword)) {
                return null;
            }
            if (!PasswordUtil.isHashed(storedPassword)) {
                try (PreparedStatement update = connection.prepareStatement(
                        "UPDATE user SET password=? WHERE email=? AND password=?")) {
                    update.setString(1, PasswordUtil.hash(password));
                    update.setString(2, email);
                    update.setString(3, storedPassword);
                    update.executeUpdate();
                }
            }
            user account = new user();
            account.setEmail(email);
            account.setStatus(status);
            return account;
        }
    }

    public static String getSecurityQuestion(String email) throws SQLException {
        String query = "SELECT securityQuestion FROM user WHERE email=?";
        try (Connection connection = getConnection();
                PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, email);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? result.getString("securityQuestion") : null;
            }
        }
    }

    public static boolean resetPassword(String email, String answer, String newPassword) throws SQLException {
        String storedAnswer;
        try (Connection connection = getConnection();
                PreparedStatement lookup = connection.prepareStatement(
                        "SELECT answer FROM user WHERE email=?")) {
            lookup.setString(1, email);
            try (ResultSet result = lookup.executeQuery()) {
                if (!result.next()) {
                    return false;
                }
                storedAnswer = result.getString("answer");
            }
            if (!PasswordUtil.matches(normalizeAnswer(answer), storedAnswer)) {
                return false;
            }
            try (PreparedStatement update = connection.prepareStatement(
                    "UPDATE user SET password=?,answer=? WHERE email=? AND answer=?")) {
                update.setString(1, PasswordUtil.hash(newPassword));
                update.setString(2, PasswordUtil.hash(normalizeAnswer(answer)));
                update.setString(3, email);
                update.setString(4, storedAnswer);
                return update.executeUpdate() == 1;
            }
        }
    }

    private static String normalizeAnswer(String answer) {
        return answer == null ? "" : answer.trim().toLowerCase(Locale.ROOT);
    }

    private static Connection getConnection() throws SQLException {
        Connection connection = ConnectionProvider.getCon();
        if (connection == null) {
            throw new SQLException("The database connection could not be established.");
        }
        return connection;
    }
}
