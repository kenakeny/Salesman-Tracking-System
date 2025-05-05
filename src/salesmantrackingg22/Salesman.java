/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package salesmantrackingg22;
import java.sql.*;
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

    public ArrayList<String> ViewCommissions() throws SQLException {
        String sql = "SELECT r.record_id, r.date, r.amount, c.status, c.amount AS commission_amount "
                + "FROM sales_records r "
                + "JOIN commissions c ON r.record_id = c.record_id "
                + "WHERE r.salesman_id = ? ORDER BY r.record_id";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, salesmanID);
            ArrayList<String> commissionList = new ArrayList<>();
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    commissionList.add("ID: " + rs.getInt("record_id")
                            + ", Date: " + rs.getDate("date")
                            + ", Sale Amount: " + rs.getDouble("amount")
                            + ", Commission Amount: " + rs.getDouble("commission_amount")
                            + ", Status: " + rs.getString("status"));
                }
            }
            return commissionList;
        }
    }

    public ArrayList<Destination> ViewDestinations() throws SQLException {
        String sql = "SELECT d.destination_id, d.location FROM destinations d "
                + "JOIN destination_salesmen ds ON d.destination_id = ds.destination_id "
                + "WHERE ds.salesman_id = ? ORDER BY d.location";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, salesmanID);
            ArrayList<Destination> destinationList = new ArrayList<>();
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    destinationList.add(new Destination(rs.getInt("destination_id"), rs.getString("location")));
                }
            }
            return destinationList;
        }
    }

    public List<SalesRecord> getSalesRecords() throws SQLException {
        String sql = "SELECT r.record_id, r.date, r.amount, r.destination_id FROM sales_records r "
                + "WHERE r.salesman_id = ? ORDER BY r.record_id";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, salesmanID);
            List<SalesRecord> records = new ArrayList<>();
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    SalesRecord record = new SalesRecord(
                            rs.getDate("date").toLocalDate(), rs.getDouble("amount"), salesmanID);
                    record.setRecordID(rs.getInt("record_id"));
                    record.setDestinationID(rs.getInt("destination_id"));
                    records.add(record);
                }
            }
            return records;
        }
    }

    /**
     * Saves the sale together with its pending commission at the default base rate.
     *
     * @return the new record's ID
     */
    public int addSale(Date date, double amount, int d_id) throws SQLException {
        double commission = CommissionCalculator.DEFAULT.baseCommission(amount);
        return inTransaction(conn -> {
            int recordId;
            try (PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO sales_records (salesman_id, destination_id, amount, date) VALUES (?, ?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, salesmanID);
                ps.setInt(2, d_id);
                ps.setDouble(3, amount);
                ps.setDate(4, date);
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    keys.next();
                    recordId = keys.getInt(1);
                }
            }
            try (PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO commissions (record_id, amount, status) VALUES (?, ?, 'PENDING')")) {
                ps.setInt(1, recordId);
                ps.setDouble(2, commission);
                ps.executeUpdate();
            }
            return recordId;
        });
    }

    /**
     * Updates the sale and its commission. A commission that was already paid keeps its amount.
     *
     * @return false if this salesman has no such record
     */
    public boolean editSale(int recordId, Date date, double amount, int d_id) throws SQLException {
        double commission = CommissionCalculator.DEFAULT.baseCommission(amount);
        return inTransaction(conn -> {
            try (PreparedStatement ps = conn.prepareStatement(
                    "UPDATE sales_records SET date = ?, amount = ?, destination_id = ? "
                    + "WHERE record_id = ? AND salesman_id = ?")) {
                ps.setDate(1, date);
                ps.setDouble(2, amount);
                ps.setInt(3, d_id);
                ps.setInt(4, recordId);
                ps.setInt(5, salesmanID);
                if (ps.executeUpdate() == 0) {
                    return false;
                }
            }
            try (PreparedStatement ps = conn.prepareStatement(
                    "UPDATE commissions SET amount = ? WHERE record_id = ? AND status <> 'PAID'")) {
                ps.setDouble(1, commission);
                ps.setInt(2, recordId);
                ps.executeUpdate();
            }
            return true;
        });
    }

    /** @return false if this salesman has no such record */
    public boolean removeSale(int recordId) throws SQLException {
        return inTransaction(conn -> {
            try (PreparedStatement ps = conn.prepareStatement(
                    "DELETE FROM commissions WHERE record_id IN "
                    + "(SELECT r.record_id FROM sales_records r WHERE r.record_id = ? AND r.salesman_id = ?)")) {
                ps.setInt(1, recordId);
                ps.setInt(2, salesmanID);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = conn.prepareStatement(
                    "DELETE FROM sales_records WHERE record_id = ? AND salesman_id = ?")) {
                ps.setInt(1, recordId);
                ps.setInt(2, salesmanID);
                return ps.executeUpdate() > 0;
            }
        });
    }

    public double getTotalSales() throws SQLException {
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(
                        "SELECT SUM(amount) FROM sales_records WHERE salesman_id = ?")) {
            ps.setInt(1, salesmanID);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getDouble(1) : 0;
            }
        }
    }

    private interface SqlWork<T> {
        T run(Connection conn) throws SQLException;
    }

    /** Rolls back on failure: Derby refuses to close a connection with an open transaction. */
    private static <T> T inTransaction(SqlWork<T> work) throws SQLException {
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                T result = work.run(conn);
                conn.commit();
                return result;
            } catch (SQLException | RuntimeException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    public double getSalesGoal() { return salesGoal; }
    public void setSalesGoal(double salesGoal) {
        this.salesGoal = InputValidator.nonNegative(salesGoal, "Sales goal");
    }

    @Override
    public String toString() {
        return "Salesman{" + "ID=" + salesmanID +  ", goal=" + salesGoal + ", " + super.toString() + "}";
    }
}
