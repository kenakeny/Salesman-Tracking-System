package salesmantrackingg22;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/** Creates any missing tables. Safe to run on every start: existing tables and data are untouched. */
public final class SchemaInitializer {

    private static final String TABLE_EXISTS = "X0Y32"; // Derby has no CREATE TABLE IF NOT EXISTS

    // Ordered so that referenced tables come first.
    private static final String[] TABLES = {
        "CREATE TABLE admins ("
        + "admin_id INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY, "
        + "username VARCHAR(100) NOT NULL UNIQUE, "
        + "password VARCHAR(100) NOT NULL)",

        "CREATE TABLE salesmen ("
        + "salesman_id INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY, "
        + "username VARCHAR(100) NOT NULL UNIQUE, "
        + "password VARCHAR(100) NOT NULL, "
        + "sales_goal DOUBLE NOT NULL CHECK (sales_goal >= 0))",

        "CREATE TABLE destinations ("
        + "destination_id INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY, "
        + "location VARCHAR(100) NOT NULL UNIQUE)",

        "CREATE TABLE destination_salesmen ("
        + "destination_id INT NOT NULL REFERENCES destinations (destination_id), "
        + "salesman_id INT NOT NULL REFERENCES salesmen (salesman_id), "
        + "PRIMARY KEY (destination_id, salesman_id))",

        "CREATE TABLE sales_records ("
        + "record_id INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY, "
        + "salesman_id INT NOT NULL REFERENCES salesmen (salesman_id), "
        + "destination_id INT NOT NULL REFERENCES destinations (destination_id), "
        + "amount DOUBLE NOT NULL CHECK (amount >= 0), "
        + "date DATE NOT NULL)",

        "CREATE TABLE commissions ("
        + "commission_id INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY, "
        + "record_id INT NOT NULL REFERENCES sales_records (record_id), "
        + "amount DOUBLE NOT NULL CHECK (amount >= 0), "
        + "status VARCHAR(20) NOT NULL, "
        + "threshold1 DOUBLE, threshold2 DOUBLE, threshold3 DOUBLE, "
        + "percentage1 DOUBLE, percentage2 DOUBLE, percentage3 DOUBLE)",

        "CREATE TABLE reports ("
        + "report_id INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY, "
        + "date DATE NOT NULL, "
        + "total_sales DOUBLE NOT NULL, "
        + "total_commission DOUBLE NOT NULL, "
        + "report_type VARCHAR(50) NOT NULL)"
    };

    private SchemaInitializer() {
    }

    public static void initialize() throws SQLException {
        try (Connection conn = DBConnection.getConnection(); Statement statement = conn.createStatement()) {
            for (String table : TABLES) {
                try {
                    statement.executeUpdate(table);
                } catch (SQLException e) {
                    if (!TABLE_EXISTS.equals(e.getSQLState())) {
                        throw e;
                    }
                }
            }
        }
    }

    public static boolean hasAdmin() throws SQLException {
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement("SELECT admin_id FROM admins");
                ResultSet rs = ps.executeQuery()) {
            return rs.next();
        }
    }

    /** A new database has no accounts, so the first administrator has to be created here. */
    public static void createAdmin(String username, String password) throws SQLException {
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO admins (username, password) VALUES (?, ?)")) {
            ps.setString(1, InputValidator.required(username, "Username"));
            ps.setString(2, InputValidator.required(password, "Password"));
            ps.executeUpdate();
        }
    }
}
