package dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import model.CafeBill;

public class billDao {
    private billDao() {
    }

    public static void initializeSchema() throws SQLException {
        String createBills = "CREATE TABLE IF NOT EXISTS cafe_bill ("
                + "bill_id BIGINT AUTO_INCREMENT PRIMARY KEY,"
                + "user_email VARCHAR(200) NOT NULL,"
                + "created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,"
                + "total DECIMAL(10,2) NOT NULL,"
                + "INDEX idx_cafe_bill_email_date (user_email, created_at))";
        String createItems = "CREATE TABLE IF NOT EXISTS cafe_bill_item ("
                + "bill_item_id BIGINT AUTO_INCREMENT PRIMARY KEY,"
                + "bill_id BIGINT NOT NULL,"
                + "item_name VARCHAR(120) NOT NULL,"
                + "category VARCHAR(60) NOT NULL,"
                + "unit_price DECIMAL(10,2) NOT NULL,"
                + "quantity INT NOT NULL,"
                + "line_total DECIMAL(10,2) NOT NULL,"
                + "CONSTRAINT fk_cafe_bill_item_bill FOREIGN KEY (bill_id) "
                + "REFERENCES cafe_bill(bill_id) ON DELETE CASCADE)";
        try (Connection connection = getConnection();
                Statement statement = connection.createStatement()) {
            statement.execute(createBills);
            statement.execute(createItems);
        }
    }

    public static long save(String userEmail, List<CafeBill.Line> lines) throws SQLException {
        if (lines == null || lines.isEmpty()) {
            throw new IllegalArgumentException("A bill must contain at least one item.");
        }

        String createBill = "INSERT INTO cafe_bill (user_email,total) VALUES (?,?)";
        String createLine = "INSERT INTO cafe_bill_item "
                + "(bill_id,item_name,category,unit_price,quantity,line_total) VALUES (?,?,?,?,?,?)";
        try (Connection connection = getConnection()) {
            connection.setAutoCommit(false);
            try {
                long billId;
                try (PreparedStatement billStatement = connection.prepareStatement(
                        createBill, Statement.RETURN_GENERATED_KEYS)) {
                    billStatement.setString(1, userEmail);
                    billStatement.setBigDecimal(2, totalOf(lines));
                    billStatement.executeUpdate();
                    try (ResultSet keys = billStatement.getGeneratedKeys()) {
                        if (!keys.next()) {
                            throw new SQLException("The database did not return the new bill number.");
                        }
                        billId = keys.getLong(1);
                    }
                }

                try (PreparedStatement lineStatement = connection.prepareStatement(createLine)) {
                    for (CafeBill.Line line : lines) {
                        lineStatement.setLong(1, billId);
                        lineStatement.setString(2, line.getItemName());
                        lineStatement.setString(3, line.getCategory());
                        lineStatement.setBigDecimal(4, line.getUnitPrice());
                        lineStatement.setInt(5, line.getQuantity());
                        lineStatement.setBigDecimal(6, line.getLineTotal());
                        lineStatement.addBatch();
                    }
                    lineStatement.executeBatch();
                }
                connection.commit();
                return billId;
            } catch (SQLException ex) {
                try {
                    connection.rollback();
                } catch (SQLException rollbackError) {
                    ex.addSuppressed(rollbackError);
                }
                throw ex;
            }
        }
    }

    public static List<CafeBill> getRecent(String userEmail) throws SQLException {
        String query = "SELECT bill_id,user_email,created_at,total FROM cafe_bill "
                + "WHERE user_email=? ORDER BY created_at DESC,bill_id DESC LIMIT 100";
        List<CafeBill> bills = new ArrayList<CafeBill>();
        try (Connection connection = getConnection();
                PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, userEmail);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    bills.add(new CafeBill(result.getLong("bill_id"),
                            result.getString("user_email"),
                            result.getTimestamp("created_at"),
                            result.getBigDecimal("total")));
                }
            }
        }
        return bills;
    }

    public static List<CafeBill.Line> getLines(long billId) throws SQLException {
        String query = "SELECT item_name,category,unit_price,quantity FROM cafe_bill_item "
                + "WHERE bill_id=? ORDER BY bill_item_id";
        List<CafeBill.Line> lines = new ArrayList<CafeBill.Line>();
        try (Connection connection = getConnection();
                PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setLong(1, billId);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    lines.add(new CafeBill.Line(
                            result.getString("item_name"),
                            result.getString("category"),
                            result.getBigDecimal("unit_price"),
                            result.getInt("quantity")));
                }
            }
        }
        return lines;
    }

    public static List<CafeBill.Line> getLines(long billId, String userEmail) throws SQLException {
        String query = "SELECT i.item_name,i.category,i.unit_price,i.quantity "
                + "FROM cafe_bill_item i JOIN cafe_bill b ON b.bill_id=i.bill_id "
                + "WHERE i.bill_id=? AND b.user_email=? ORDER BY i.bill_item_id";
        List<CafeBill.Line> lines = new ArrayList<CafeBill.Line>();
        try (Connection connection = getConnection();
                PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setLong(1, billId);
            statement.setString(2, userEmail);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    lines.add(new CafeBill.Line(
                            result.getString("item_name"),
                            result.getString("category"),
                            result.getBigDecimal("unit_price"),
                            result.getInt("quantity")));
                }
            }
        }
        return lines;
    }

    private static BigDecimal totalOf(List<CafeBill.Line> lines) {
        BigDecimal total = BigDecimal.ZERO;
        for (CafeBill.Line line : lines) {
            total = total.add(line.getLineTotal());
        }
        return total;
    }

    private static Connection getConnection() throws SQLException {
        Connection connection = ConnectionProvider.getCon();
        if (connection == null) {
            throw new SQLException("The database connection could not be established.");
        }
        return connection;
    }
}
