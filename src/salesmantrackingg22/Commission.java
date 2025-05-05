/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package salesmantrackingg22;
import java.sql.*;
/**
 *
 * @author user
 */
public class Commission {
    private int commissionID;
    private double amount;
    private String status;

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

    /**
     * Stores the threshold rules on every existing commission, in one statement so they can't be half applied.
     * shortcut: the rules are only stored, nothing computes with them yet; when they should set the
     * commission of new sales, move them to a table of their own.
     *
     * @return false if there are no commissions to store them on
     */
    public static boolean updateRules(double threshold1, double threshold2, double threshold3,
            double percentage1, double percentage2, double percentage3) throws SQLException {
        InputValidator.nonNegative(threshold1, "Threshold 1");
        InputValidator.nonNegative(threshold2, "Threshold 2");
        InputValidator.nonNegative(threshold3, "Threshold 3");
        if (threshold1 >= threshold2 || threshold2 >= threshold3) {
            throw new IllegalArgumentException("Thresholds must be in ascending order.");
        }
        InputValidator.percentage(percentage1, "Percentage 1");
        InputValidator.percentage(percentage2, "Percentage 2");
        InputValidator.percentage(percentage3, "Percentage 3");

        String sql = "UPDATE commissions SET threshold1 = ?, threshold2 = ?, threshold3 = ?, "
                + "percentage1 = ?, percentage2 = ?, percentage3 = ?";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDouble(1, threshold1);
            ps.setDouble(2, threshold2);
            ps.setDouble(3, threshold3);
            ps.setDouble(4, percentage1);
            ps.setDouble(5, percentage2);
            ps.setDouble(6, percentage3);
            return ps.executeUpdate() > 0;
        }
    }
}
