/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Controller;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Date;
import salesmantrackingg22.*;


/**
 *
 * @author user
 */
public class SalesmanInteraction {

    private Salesman salesman;

    public SalesmanInteraction() {
        salesman = null;
    }

    public Salesman getSalesman() {
        return salesman;
    }

    public boolean verifyLogin(String username, String password) {
        String sql = "SELECT salesman_id, password, sales_goal FROM salesmen WHERE username = ?";

        try (Connection connection = DBConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, username);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next() || !password.equals(resultSet.getString("password"))) {
                    return false;
                }
                this.salesman = new Salesman(resultSet.getInt("salesman_id"), username, password,
                        "Sales User", resultSet.getDouble("sales_goal"));
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /** The logged-in salesman's sales, or an empty list if nobody is logged in. */
    public List<SalesRecord> getSalesRecords() {
        try {
            return salesman == null ? new ArrayList<>() : salesman.getSalesRecords();
        } catch (SQLException e) {
            // Not an empty list: that would show a database failure as "no sales"
            throw new IllegalStateException("Could not load the sales records.", e);
        }
    }

    /** The logged-in salesman's total sales, or 0 if nobody is logged in. */
    public double calculateTSales() {
        try {
            return salesman == null ? 0 : salesman.getTotalSales();
        } catch (SQLException e) {
            throw new IllegalStateException("Could not load the total sales.", e);
        }
    }

    public GoalProgress getGoalProgress() {
        return new GoalProgress(calculateTSales(), salesman == null ? 0 : salesman.getSalesGoal());
    }

    public List<String> displayCommissions() throws SQLException {
        return salesman.ViewCommissions();
    }

    public List<Destination> displayDestination() throws SQLException {
        return salesman.ViewDestinations();
    }

    /** @return the new record's ID */
    public int AddSale(LocalDate date, double amount, int d_id) throws SQLException {
        return salesman.addSale(Date.valueOf(date), amount, d_id);
    }

    public boolean editSale(int recordId, LocalDate date, double amount, int d_id) throws SQLException {
        return salesman.editSale(recordId, Date.valueOf(date), amount, d_id);
    }

    public boolean removeSale(int recordId) throws SQLException {
        return salesman.removeSale(recordId);
    }
}
