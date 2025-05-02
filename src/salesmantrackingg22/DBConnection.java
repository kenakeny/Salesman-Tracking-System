package salesmantrackingg22;

import java.sql.Connection;

import java.sql.DriverManager;
import java.sql.SQLException;



public class DBConnection {
private static final String URL = "jdbc:derby://localhost:1527/bue";
    private static final String USER = "bue";      
    private static final String PASSWORD = "bue";   
    // Establishing a connection to the database
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}