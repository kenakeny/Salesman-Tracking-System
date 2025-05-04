/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Controller;

import java.util.ArrayList;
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
     salesman=null;
}

public Salesman getSalesman() {
return salesman;}
    
public boolean verifyLogin(String username, String password) {
    String sql = "SELECT salesman_id, username, password, sales_goal FROM salesmen WHERE username = ?";

    try (Connection connection = DBConnection.getConnection();
         PreparedStatement statement = connection.prepareStatement(sql)) {

        statement.setString(1, username);
        ResultSet resultSet = statement.executeQuery();

        if (resultSet.next()) {
            String storedPassword = resultSet.getString("password");

            if (password.equals(storedPassword)) {
                int salesmanId = resultSet.getInt("salesman_id");
                double salesGoal = resultSet.getDouble("sales_goal");

                this.salesman = new Salesman(salesmanId, username, storedPassword, "Sales User", salesGoal);
                return true;
            } else {
                // Password mismatch
                return false;
            }
        } else {
            // No salesman with the given username found
            return false;
        }
    } catch (SQLException e) {
        e.printStackTrace();
        return false;
    }
}
ArrayList<String> displayCommissions(){
    try{
        return this.salesman.ViewCommissions(this.salesman.getUsername());
    }catch(SQLException e){
        return null;
    }
}
ArrayList<String> displayDestination(){
    try{
        return this.salesman.ViewDestinations(this.salesman.getUsername());
    }catch(SQLException e){
        return null;
    }
}
void AddSale( double amount, int d_id) throws SQLException{
    Date date = new Date(System.currentTimeMillis());
    salesman.addSale(date , amount, d_id);
}
boolean editSale(int recordId, double amount, int d_id) throws SQLException{
    Date date = new Date(System.currentTimeMillis());
    salesman.editSale(recordId, date, amount, d_id);
    return true;
}
boolean removeSale(int recordId) throws SQLException{
    salesman.removeSale(recordId);
    return true;
}
void getTotalSales() throws SQLException{
    salesman.getTotalSales();
}
}
