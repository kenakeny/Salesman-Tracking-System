package salesmantrackingg22;

import java.sql.*;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Admin extends User {

    private int adminId;
    private String name;

    public Admin(int adminId, String username, String password, String name) {
        super(username, password);
        this.adminId = adminId;
        this.name = name;
    }

    public boolean assignDestination(int salesmanId, int destinationId) throws SQLException {
        String sql = "INSERT INTO destination_salesmen (destination_id, salesman_id) VALUES (?, ?)";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, destinationId);
            ps.setInt(2, salesmanId);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean createNewDestination(String location) {
        InputValidator.required(location, "Location");
        String sql = "INSERT INTO destinations (location) VALUES (?)";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, location);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean createNewSalesman(String username, String password, double salesGoal) {
        InputValidator.required(username, "Username");
        InputValidator.required(password, "Password");
        InputValidator.nonNegative(salesGoal, "Sales goal");
        String sql = "INSERT INTO salesmen (username, password, sales_goal) VALUES (?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            ps.setDouble(3, salesGoal);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /** @return false if there is no such salesman */
    public boolean setSalesGoal(int salesmanId, double salesGoal) throws SQLException {
        InputValidator.nonNegative(salesGoal, "Sales goal");
        String sql = "UPDATE salesmen SET sales_goal = ? WHERE salesman_id = ?";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDouble(1, salesGoal);
            ps.setInt(2, salesmanId);
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Saves the totals up to and including the given date.
     *
     * @param g 0 if id is a salesman, anything else if it is a destination
     */
    public boolean generateSalesmanReport(int id, String reportType, LocalDate date, int g) throws SQLException {
        String idColumn = g == 0 ? "salesman_id" : "destination_id";
        String reportSql = "INSERT INTO reports (date, total_sales, total_commission, report_type) "
                + "VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(reportSql)) {
            double totalSales = sumUpTo(conn, "SELECT SUM(sr.amount) FROM sales_records sr "
                    + "WHERE sr." + idColumn + " = ? AND sr.date <= ?", id, date);
            double totalCommission = sumUpTo(conn, "SELECT SUM(c.amount) FROM commissions c "
                    + "JOIN sales_records sr ON c.record_id = sr.record_id "
                    + "WHERE sr." + idColumn + " = ? AND sr.date <= ?", id, date);
            ps.setDate(1, Date.valueOf(date));
            ps.setDouble(2, totalSales);
            ps.setDouble(3, totalCommission);
            ps.setString(4, reportType);
            return ps.executeUpdate() > 0;
        }
    }

    private static double sumUpTo(Connection conn, String sql, int id, LocalDate date) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.setDate(2, Date.valueOf(date));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getDouble(1) : 0;
            }
        }
    }

    /** @return null if there are no sales */
    public String[] viewAllSales() throws SQLException {
        String sql = "SELECT r.record_id, r.date, r.amount, s.username, COALESCE(c.status, 'NONE') AS status "
                + "FROM sales_records r "
                + "JOIN salesmen s ON r.salesman_id = s.salesman_id "
                + "LEFT JOIN commissions c ON r.record_id = c.record_id "
                + "ORDER BY r.record_id";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            List<String> salesList = new ArrayList<>();
            while (rs.next()) {
                salesList.add("ID: " + rs.getInt("record_id")
                        + ", Date: " + rs.getDate("date")
                        + ", Amount: " + rs.getDouble("amount")
                        + ", Salesman: " + rs.getString("username")
                        + ", Status: " + rs.getString("status"));
            }
            return salesList.isEmpty() ? null : salesList.toArray(new String[0]);
        }
    }

    public ArrayList<String[]> ViewReport(String reportType, String date) throws SQLException {
        String sql = "SELECT * FROM reports WHERE report_type = ? AND date = ?";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, reportType);
            ps.setString(2, date);
            ArrayList<String[]> reportList = new ArrayList<>();
            try (ResultSet rs = ps.executeQuery()) {
                SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
                while (rs.next()) {
                    reportList.add(new String[]{
                        String.valueOf(rs.getInt("report_id")),
                        sdf.format(rs.getDate("date")),
                        String.valueOf(rs.getDouble("total_sales")),
                        String.valueOf(rs.getDouble("total_commission"))
                    });
                }
            }
            return reportList;
        }
    }

    // Getters
    public int getAdminId() {
        return adminId;
    }

    public String getName() {
        return name;
    }
}
