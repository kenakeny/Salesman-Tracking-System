/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Controller;

import java.sql.*;

import java.time.LocalDate;
import java.util.ArrayList;
import salesmantrackingg22.*;

/**
 * Controller class for Admin
 *
 * @author user
 */
public class AdminInteraction {

    private Admin admin;

    public AdminInteraction() {
        this.admin = null;
    }

    public boolean verifyLogin(String username, String password) {
        String sql = "SELECT admin_id, password FROM admins WHERE username = ?";

        try (Connection connection = DBConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, username);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next() || !password.equals(resultSet.getString("password"))) {
                    return false;
                }
                this.admin = new Admin(resultSet.getInt("admin_id"), username, password, "Admin User");
                return true;
            }
        } catch (SQLException e) {
            // Print exception for debugging
            e.printStackTrace();
            return false;
        }
    }

    /** @return false if either name is unknown or the salesman is already assigned there */
    public boolean assignSalesmanToDestination(String salesmanUsername, String destinationName) {
        try {
            Integer salesmanId = findId("SELECT salesman_id FROM salesmen WHERE username = ?", salesmanUsername);
            Integer destinationId = findId("SELECT destination_id FROM destinations WHERE location = ?", destinationName);
            return salesmanId != null && destinationId != null
                    && admin.assignDestination(salesmanId, destinationId);
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    private static Integer findId(String sql, String name) throws SQLException {
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : null;
            }
        }
    }

    public boolean createNewDestination(String location) {
        return admin.createNewDestination(location);
    }

    public boolean createNewSalesman(String username, String password, double salesGoal) {
        return admin.createNewSalesman(username, password, salesGoal);
    }

    /** @param g 0 for a salesman report, anything else for a destination report */
    public boolean generateSalesmanReport(String input, String reportType, LocalDate date, int g) {
        try {
            return admin.generateSalesmanReport(Integer.parseInt(input), reportType, date, g);
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean payCommission(int recordID) throws SQLException {
        return BankingSystem.getInstance().processCommission(recordID);
    }

    public String[] viewAllSales() {
        try {
            return admin.viewAllSales(); // null if no records found
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    public boolean UpdateCommissionRulesFrame(double threshold1, double threshold2, double threshold3, double percentage1,
            double percentage2, double percentage3) throws SQLException {
        return Commission.updateRules(threshold1, threshold2, threshold3, percentage1, percentage2, percentage3);
    }

    public ArrayList<String[]> ViewReport(String reportType, String date) throws SQLException {
        return admin.ViewReport(reportType, date);
    }

    public boolean SetGoal(int salesID, double salesGoal) throws SQLException {
        return admin.setSalesGoal(salesID, salesGoal);
    }

}
