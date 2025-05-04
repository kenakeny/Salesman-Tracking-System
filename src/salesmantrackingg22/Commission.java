/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package salesmantrackingg22;
import java.sql.*;
import java.util.*;
/**
 *
 * @author user
 */
public class Commission {
    private int commissionID;
    private double amount;
    private String status;
   private static double threshold1, threshold2, threshold3;
    private static double percentage1, percentage2, percentage3;
    
    
    public Commission(double amount){this.amount=amount;}

    public int getCommissionID() {
        return commissionID;
    }

    public void setCommissionID(int commissionID) {
        this.commissionID = commissionID;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public static double getThreshold1() {
        return threshold1;
    }

    
    public static double getThreshold2() {
        return threshold2;
    }

    public static double getThreshold3() {
        return threshold3;
    }

    public static double getPercentage1() {
        return percentage1;
    }

        public static double getPercentage2() {
        return percentage2;
    }
    public static double getPercentage3() {
        return percentage3;
    }
    public static void setThreshold1(double threshold1) throws SQLException {
        String sql = "UPDATE commissions SET threshold1 = ?";

        try (Connection conn = DBConnection.getConnection()) {
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setDouble(1, threshold1);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
            throw new SQLException("Error updating threshold1.");
        }
    }

    public static void setThreshold2(double threshold2) throws SQLException {
        String sql = "UPDATE commissions SET threshold2 = ?";

        try (Connection conn = DBConnection.getConnection()) {
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setDouble(1, threshold2);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
            throw new SQLException("Error updating threshold2.");
        }
    }

    public static void setThreshold3(double threshold3) throws SQLException {
        String sql = "UPDATE commissions SET threshold3 = ?";

        try (Connection conn = DBConnection.getConnection()) {
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setDouble(1, threshold3);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
            throw new SQLException("Error updating threshold3.");
        }
    }

    public static void setPercentage1(double percentage1) throws SQLException {
        String sql = "UPDATE commissions SET percentage1 = ?";

        try (Connection conn = DBConnection.getConnection()) {
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setDouble(1, percentage1);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
            throw new SQLException("Error updating percentage1.");
        }
    }

    public static void setPercentage2(double percentage2) throws SQLException {
        String sql = "UPDATE commissions SET percentage2 = ?";

        try (Connection conn = DBConnection.getConnection()) {
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setDouble(1, percentage2);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
            throw new SQLException("Error updating percentage2.");
        }
    }

    public static void setPercentage3(double percentage3) throws SQLException {
        String sql = "UPDATE commissions SET percentage3 = ?";

        try (Connection conn = DBConnection.getConnection()) {
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setDouble(1, percentage3);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
            throw new SQLException("Error updating percentage3.");
        }
    }
}
    
