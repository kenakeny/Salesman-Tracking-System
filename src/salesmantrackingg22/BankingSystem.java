/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Singleton.java to edit this template
 */
package salesmantrackingg22;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.*;
import javax.swing.JOptionPane;
import salesmantrackingg22.DBConnection;
/**
 *
 * @author user
 */

public class BankingSystem {
    private BankingSystem() {
    }
    
    public static BankingSystem getInstance() {
        return BankingSystemHolder.INSTANCE;
    }
    
    private static class BankingSystemHolder {

        private static final BankingSystem INSTANCE = new BankingSystem();
    }
    public void processCommission(int recordID){
    try (Connection conn = DBConnection.getConnection()) {
            String sql = "UPDATE commissions SET status = 'PAID' WHERE commission_id = " +
                         "(SELECT commission_id FROM sales_records WHERE record_id = ?)";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, recordID);
            int rows = ps.executeUpdate();
            JOptionPane.showMessageDialog(null, rows !=0 ? "Commission marked as PAID." : "Record not found.");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    
}