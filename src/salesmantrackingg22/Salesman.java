/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package salesmantrackingg22;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;


public class Salesman extends User {
    private int salesmanID;
    private double salesGoal;

    public Salesman() {}

    public Salesman(int salesmanID, String username, String password, String name, double salesGoal) {
        super(username, password);
        this.salesmanID = salesmanID;
        this.salesGoal = salesGoal;
    }

    // Getters & Setters
    public int getSalesmanID() { return salesmanID; }
    public void setSalesmanID(int salesmanID) { this.salesmanID = salesmanID; }

    public ArrayList<String> ViewCommissions(String username) throws SQLException {
    try (Connection conn = DBConnection.getConnection()) {
        String sql = "SELECT r.record_id, r.date, r.amount, c.status, c.commission_amount " +
                "FROM sales_records r " +
                "JOIN salesmen s ON r.salesman_id = s.salesman_id " +
                "JOIN commissions c ON r.record_id = c.record_id " +
                "WHERE s.username = ?";
        
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setString(1, username);
        ResultSet rs = ps.executeQuery();
        
        ArrayList<String> commissionList = new ArrayList<>();
        while (rs.next()) {
            String record = "ID: " + rs.getInt("record_id") +
                    ", Date: " + rs.getDate("date") +
                    ", Sale Amount: " + rs.getDouble("amount") +
                    ", Commission Amount: " + rs.getDouble("commission_amount") +
                    ", Status: " + rs.getString("status");
            commissionList.add(record);
        }
        
        if (commissionList.isEmpty()) {
            return null;
        } else {
            return commissionList;
        }
    }
}
    public ArrayList<String> ViewDestinations(String username) throws SQLException {
    try (Connection conn = DBConnection.getConnection()) {
        
        String sql = "SELECT d.location FROM destinations AS d " +
                     "JOIN destinations_salesman ds ON d.destination_id = ds.destination_id " +
                     "WHERE ds.salesman_id = ?";
        
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setInt(1, this.salesmanID);
        ResultSet rs = ps.executeQuery();
        ArrayList<String> destinationList = new ArrayList<>();
        while (rs.next()) {
            destinationList.add(rs.getString("location"));
        }
        return destinationList;
    }
}
    public void addSale( Date date, double amount, int d_id) throws SQLException {
        try (Connection conn = DBConnection.getConnection()) {
            
            String insertSaleSql = "INSERT INTO sales_records (salesman_id, destination_id, amount, date) VALUES (?, ?, ?, ?)";
            PreparedStatement insertSalePs = conn.prepareStatement(insertSaleSql, Statement.RETURN_GENERATED_KEYS);
            insertSalePs.setInt(1, this.salesmanID);
            insertSalePs.setInt(2, d_id);
            insertSalePs.setDouble(3, amount);
            insertSalePs.setDate(4, (date));
            insertSalePs.execute();
        }
    }
    public boolean editSale(int recordId, Date date, double amount, int d_id) throws SQLException {
        try (Connection conn = DBConnection.getConnection()){
           
            // Update the sales record
            String updateSaleSql = "UPDATE sales_records SET date = ?, amount = ?, product_id = ? WHERE record_id = ?";
            PreparedStatement updateSalePs = conn.prepareStatement(updateSaleSql);
            updateSalePs.setDate(1, date);
            updateSalePs.setDouble(2, amount);
            updateSalePs.setInt(3, d_id);
            updateSalePs.setInt(4, recordId);
            updateSalePs.execute();
            return true;
            
        } catch (SQLException e) {
           
            throw e;
        }
    }
    public boolean removeSale(int recordId) throws SQLException {
        try (Connection conn = DBConnection.getConnection()){
            
            String deleteSaleSql = "DELETE FROM sales_records WHERE record_id = ?";
            PreparedStatement deleteSalePs = conn.prepareStatement(deleteSaleSql);
            deleteSalePs.setInt(1, recordId);
            deleteSalePs.execute();
            return true;
            
        } catch (SQLException e) {
            throw e;
        }
    }
    public void getTotalSales() throws SQLException {
    try (Connection conn = DBConnection.getConnection()){
        
        // Calculate total sales for this salesman
        String totalSalesSql = "SELECT SUM(amount) AS total FROM sales_records WHERE salesman_id = ?";
        PreparedStatement totalSalesPs = conn.prepareStatement(totalSalesSql);
        totalSalesPs.setInt(1, this.salesmanID);
        totalSalesPs.execute();
    }
}
    public double getSalesGoal() { return salesGoal; }
    public void setSalesGoal(double salesGoal) { this.salesGoal = salesGoal; }

    @Override
    public String toString() {
        return "Salesman{" + "ID=" + salesmanID +  "', goal=" + salesGoal + ", " + super.toString() + "}";
    }
}
