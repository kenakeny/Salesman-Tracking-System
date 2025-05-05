package salesmantrackingg22;

import java.sql.Connection;

import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {
    /** System property that replaces the default URL, e.g. jdbc:derby:salesdb;create=true for embedded Derby. */
    public static final String URL_PROPERTY = "salesman.db.url";

    private static final String DEFAULT_URL = "jdbc:derby://localhost:1527/bue";
    private static final String USER = "bue";
    private static final String PASSWORD = "bue";

    // Establishing a connection to the database
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(System.getProperty(URL_PROPERTY, DEFAULT_URL), USER, PASSWORD);
    }
}
