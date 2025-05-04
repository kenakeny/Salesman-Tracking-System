/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Controller;

import java.sql.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import salesmantrackingg22.*;
import salesmantrackingg22.DBConnection;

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
//sql has query in string form
        String sql = "SELECT admin_id, username, password FROM admins WHERE username = ?";

        try (Connection connection = DBConnection.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, username);
            ResultSet resultSet = statement.executeQuery();

            if (resultSet.next()) {
                String storedPassword = resultSet.getString("password");

                // Compare the entered password with the stored password
                if (password.equals(storedPassword)) {
                    // Successful login: create and store Admin object
                    int adminId = resultSet.getInt("admin_id");
                    this.admin = new Admin(adminId, username, storedPassword, "Admin User");
                    return true;
                } else {
                    // Password mismatch
                    return false;
                }
            } else {
                // No admin with the given username found
                return false;
            }
        } catch (SQLException e) {
            // Print exception for debugging
            e.printStackTrace();
            return false;
        }
    }

    public boolean assignSalesmanToDestination(String salesmanUsername, String destinationName) {
        try (Connection conn = DBConnection.getConnection()) {
            // Get salesman_id
            PreparedStatement ps = conn.prepareStatement("SELECT salesman_id FROM salesmen WHERE username = ?");
            ps.setString(1, salesmanUsername);
            ResultSet rs = ps.executeQuery();
            if (!rs.next()) {
                return false;
            }
            int salesmanId = rs.getInt("salesman_id");

            // Get destination_id
            ps = conn.prepareStatement("SELECT destination_id FROM destinations WHERE location = ?");
            ps.setString(1, destinationName);
            rs = ps.executeQuery();
            if (!rs.next()) {
                return false;
            }
            int destinationId = rs.getInt("destination_id");

            // call admin function
            return admin.assignDestination(salesmanId, destinationId);
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public void createNewDestination(String location) {
        boolean success = admin.createNewDestination(location);
        if (success) {
            JOptionPane.showMessageDialog(null, " Destination created successfully.");
        } else {
            JOptionPane.showMessageDialog(null, " Failed to create destination.");
        }
    }

    public void createNewSalesman(String username, String password, double salesGoal) {
        boolean success = admin.createNewSalesman(username, password, salesGoal);
        if (success) {
            JOptionPane.showMessageDialog(null, " Salesman created successfully.");
        } else {
            JOptionPane.showMessageDialog(null, "Failed to create salesman.");
        }
    }

    public void setSalesmanSalesGoal(int salesmanID, double salesGoal) {
        try {
            boolean success = admin.setSalesGoal(salesmanID, salesGoal);
            JOptionPane.showMessageDialog(null, success ? "Goal updated." : "Salesman not found.");
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "Database error.");
        }
    }

    public boolean generateSalesmanReport(String input, String reportType, LocalDate date, int g) {
        try {
            if (g != 0) {
                // Sales for destination
                return admin.generateSalesmanReport(Integer.parseInt(input), reportType, date, g);
            } else {
                // Sales for salesman
                return admin.generateSalesmanReport(Integer.parseInt(input), reportType, date, g);
            }
        } catch (SQLException e) {
            return false;
        }
    }

    public void payCommission(int recordID) {
        BankingSystem.getInstance().processCommission(recordID);
    }

    public String[] viewAllSales() {
        try {
            String[] salesData = admin.viewAllSales();
            return salesData; // return null if no records found
        } catch (SQLException e) {
            e.printStackTrace();
            return null; // 
        }
    }

    public void UpdateCommissionRulesFrame(double threshold1, double threshold2, double threshold3, double percentage1,
            double percentage2, double percentage3) {
        try {
            Commission.setThreshold1(threshold1); // Update threshold1
            Commission.setThreshold2(threshold2);// Update threshold2
            Commission.setThreshold3(threshold3);// Update threshold3
            Commission.setPercentage1(percentage1); // Update percentage1
            Commission.setPercentage2(percentage2); // Update percentage2
            Commission.setPercentage3(percentage3); // Update percentage3

        } catch (SQLException e) {

        }
    }

    public ArrayList<String[]> ViewReport(String reportType, String date) throws SQLException {
        try {
            return admin.ViewReport(reportType, date);
        } catch (SQLException e) {

            return null;
        }
    }

    public void SetGoal(int salesID, double salesGoal) {

        admin.setGoal(salesID, salesGoal);
    }

}
