/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Singleton.java to edit this template
 */
package salesmantrackingg22;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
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

    /** @return false if the sale has no commission left to pay */
    public boolean processCommission(int recordID) throws SQLException {
        String sql = "UPDATE commissions SET status = 'PAID' "
                + "WHERE record_id = ? AND (status IS NULL OR status <> 'PAID')";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, recordID);
            return ps.executeUpdate() > 0;
        }
    }
}
