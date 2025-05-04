package salesmantrackingg22;

import java.sql.*;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import salesmantrackingg22.DBConnection;

public class Admin extends User {

    private int adminId;
    private String name;

    public Admin(int adminId, String username, String password, String name) {
        super(username, password);
        this.adminId = adminId;
        this.name = name;
    }

    public boolean assignDestination(int salesmanId, int destinationId) throws SQLException {
        try (Connection conn = DBConnection.getConnection()) {
            String sql = "INSERT INTO destination_salesmen (destination_id, salesman_id) VALUES (?, ?)";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, destinationId);
            ps.setInt(2, salesmanId);
            return true;
        }
        
    }

    public boolean createNewDestination(String location) {
        try (Connection conn = DBConnection.getConnection()) {
            String sql = "INSERT INTO destinations (location) VALUES (?)";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, location);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean createNewSalesman(String username, String password, double salesGoal) {
        try (Connection conn = DBConnection.getConnection()) {
            String sql = "INSERT INTO salesmen (username, password, sales_goal) VALUES (?, ?, ?)";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, username);
            ps.setString(2, password);
            ps.setDouble(3, salesGoal);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean setSalesGoal(int salesmanId, double salesGoal) throws SQLException {
        try (Connection conn = DBConnection.getConnection()) {
            String sql = "UPDATE salesmen SET sales_goal = ? WHERE salesman_id = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setDouble(1, salesGoal);
            ps.setInt(2, salesmanId);
            return true;
        }
    }

    public boolean generateSalesmanReport(int id, String reportType, LocalDate date, int g) throws SQLException {
        try (Connection conn = DBConnection.getConnection()) {
            if (g == 0) { // Calculate sales for salesman
                String salesSql = "SELECT SUM(amount) FROM sales_records WHERE salesman_id = ? AND date < ?";
                PreparedStatement salesPs = conn.prepareStatement(salesSql);
                salesPs.setInt(1, id);
                salesPs.setDate(2, Date.valueOf(date));
                ResultSet salesRs = salesPs.executeQuery();
                double totalSales = salesRs.next() ? salesRs.getDouble(1) : 0;

                // Calculate total commission for salesman
                String commSql = "SELECT SUM(c.amount) FROM commissions c "
                        + "JOIN sales_records sr ON c.record_id = sr.record_id "
                        + "WHERE sr.salesman_id = ? AND sr.date < ?";
                PreparedStatement commPs = conn.prepareStatement(commSql);
                commPs.setInt(1, id);
                commPs.setDate(2, Date.valueOf(date));
                ResultSet commRs = commPs.executeQuery();
                double totalCommission = commRs.next() ? commRs.getDouble(1) : 0;

                // Save report to database
                String reportSql = "INSERT INTO reports (date, total_sales, total_commission, report_type) "
                        + "VALUES (?, ?, ?, ?)";
                PreparedStatement reportPs = conn.prepareStatement(reportSql);
                reportPs.setDate(1, Date.valueOf(date));
                reportPs.setDouble(2, totalSales);
                reportPs.setDouble(3, totalCommission);
                reportPs.setString(4, reportType);
                return reportPs.executeUpdate() > 0;

            } else { // Calculate sales for destination
                String salesSql = "SELECT SUM(amount) FROM sales_records WHERE destination_id = ? AND date < ?";
                PreparedStatement salesPs = conn.prepareStatement(salesSql);
                salesPs.setInt(1, id);
                salesPs.setDate(2, Date.valueOf(date));
                ResultSet salesRs = salesPs.executeQuery();
                double totalSales = salesRs.next() ? salesRs.getDouble(1) : 0;

                // Calculate commission for destination
                String commSql = "SELECT SUM(c.amount) FROM commissions c "
                        + "JOIN sales_records sr ON c.record_id = sr.record_id "
                        + "WHERE sr.destination_id = ? AND sr.date < ?";
                PreparedStatement commPs = conn.prepareStatement(commSql);
                commPs.setInt(1, id);
                commPs.setDate(2, Date.valueOf(date));
                ResultSet commRs = commPs.executeQuery();
                double totalCommission = commRs.next() ? commRs.getDouble(1) : 0;

                // Save the report 
                String reportSql = "INSERT INTO reports (date, total_sales, total_commission, report_type) "
                        + "VALUES (?, ?, ?, ?)";
                PreparedStatement reportPs = conn.prepareStatement(reportSql);
                reportPs.setDate(1, Date.valueOf(date));
                reportPs.setDouble(2, totalSales);
                reportPs.setDouble(3, totalCommission);
                reportPs.setString(4, reportType);
                return reportPs.executeUpdate() > 0;
            }
        }
    }

    public String[] viewAllSales() throws SQLException {
        try (Connection conn = DBConnection.getConnection()) {
            String sql = "SELECT r.record_id, r.date, r.amount, s.username, c.status "
                    + "FROM sales_records r "
                    + "JOIN salesmen s ON r.salesman_id = s.salesman_id "
                    + "JOIN commissions c ON r.record_id = c.record_id";
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            List<String> salesList = new ArrayList<>();
            while (rs.next()) {
                String record = "ID: " + rs.getInt("record_id")
                        + ", Date: " + rs.getDate("date")
                        + ", Amount: " + rs.getDouble("amount")
                        + ", Salesman: " + rs.getString("username")
                        + ", Status: " + rs.getString("status");
                salesList.add(record);
            }

            if (salesList.isEmpty()) {
                return null;
            } else {
                String[] result = new String[salesList.size()];
                for (int i = 0; i < salesList.size(); i++) {
                    result[i] = salesList.get(i);
                }
                return result;
            }
        }
    }

    public ArrayList<String[]> ViewReport(String reportType, String date) throws SQLException {
        ArrayList<String[]> reportList = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection()) {
            String sql = "SELECT * FROM reports WHERE report_type = ? AND date = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, reportType);
            ps.setString(2, date); // Set the date parameter

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                int reportId = rs.getInt("report_id");
                Date reportDate = rs.getDate("date");
                double totalSales = rs.getDouble("total_sales");
                double totalCommission = rs.getDouble("total_commission");

                SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
                String formattedDate = sdf.format(reportDate);

                String[] reportData = {
                    String.valueOf(reportId), // Convert int to string
                    formattedDate, // Format date to string
                    String.valueOf(totalSales), // Convert double to string
                    String.valueOf(totalCommission) // Convert double to string
                };
                reportList.add(reportData);
            }
        } catch (SQLException e) {
            return null;
        }

        return reportList; // Return the list of reports
    }

    // Getters
    public int getAdminId() {
        return adminId;
    }

    public String getName() {
        return name;
    }

    public void setGoal(int salesmanID, double salesGoal) {
        // Validate salesGoal
        if (salesGoal < 0) {
            throw new IllegalArgumentException("Sales goal must be a positive number.");
        }
        String sql = "UPDATE salesmen SET sales_goal = ? WHERE salesman_id = ?";

        try (Connection conn = DBConnection.getConnection()) {
            // Prepare the SQL statement
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setDouble(1, salesGoal);
            ps.setInt(2, salesmanID);

            // Execute the update
            ps.executeUpdate();

        } catch (SQLException e) {
            return;
        }
    }
}
