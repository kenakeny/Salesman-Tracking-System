package salesmantrackingg22;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.function.ToDoubleFunction;

/** Leaderboard, destination breakdown and CSV exports. */
public final class SalesAnalytics {

    public record SalesmanPerformance(int salesmanId, String username, int dealCount,
            GoalProgress progress, double commission) {

        public double totalSales() {
            return progress.totalSales();
        }

        public double averageDeal() {
            return dealCount == 0 ? 0 : totalSales() / dealCount;
        }

        public double goalAttainment() {
            return progress.completionPercent();
        }
    }

    public record DestinationSales(String location, int dealCount, double totalSales) {
    }

    private SalesAnalytics() {
    }

    /**
     * All salesmen, best first, including those with no sales. Ties are ordered by username.
     *
     * @param metric what to rank by, e.g. {@code SalesmanPerformance::averageDeal}
     */
    public static List<SalesmanPerformance> leaderboard(CommissionCalculator calculator,
            ToDoubleFunction<SalesmanPerformance> metric) throws SQLException {
        String sql = "SELECT s.salesman_id, s.username, s.sales_goal, "
                + "COUNT(r.record_id) AS deals, SUM(r.amount) AS sales_total "
                + "FROM salesmen s LEFT JOIN sales_records r ON r.salesman_id = s.salesman_id "
                + "GROUP BY s.salesman_id, s.username, s.sales_goal";
        List<SalesmanPerformance> board = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                // getDouble returns 0 for the NULL sum of a salesman without sales
                GoalProgress progress = new GoalProgress(rs.getDouble("sales_total"), rs.getDouble("sales_goal"));
                board.add(new SalesmanPerformance(rs.getInt("salesman_id"), rs.getString("username"),
                        rs.getInt("deals"), progress, calculator.calculate(progress)));
            }
        }
        board.sort(Comparator.comparingDouble(metric).reversed()
                .thenComparing(SalesmanPerformance::username));
        return board;
    }

    /** Sales per destination, highest total first, including destinations with no sales. */
    public static List<DestinationSales> destinationBreakdown() throws SQLException {
        String sql = "SELECT d.location, COUNT(r.record_id) AS deals, SUM(r.amount) AS sales_total "
                + "FROM destinations d LEFT JOIN sales_records r ON r.destination_id = d.destination_id "
                + "GROUP BY d.destination_id, d.location";
        List<DestinationSales> breakdown = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                breakdown.add(new DestinationSales(rs.getString("location"),
                        rs.getInt("deals"), rs.getDouble("sales_total")));
            }
        }
        breakdown.sort(Comparator.comparingDouble(DestinationSales::totalSales).reversed()
                .thenComparing(DestinationSales::location));
        return breakdown;
    }

    /** One row per sale, with the commission recorded for it. Overwrites the file. */
    public static void exportSalesCsv(Path file) throws SQLException, IOException {
        String sql = "SELECT r.record_id, r.date, s.username, COALESCE(d.location, '') AS location, "
                + "r.amount, c.amount AS commission, COALESCE(c.status, 'NONE') AS status "
                + "FROM sales_records r "
                + "JOIN salesmen s ON s.salesman_id = r.salesman_id "
                + "LEFT JOIN destinations d ON d.destination_id = r.destination_id "
                + "LEFT JOIN commissions c ON c.record_id = r.record_id "
                + "ORDER BY r.record_id";
        List<String> lines = new ArrayList<>();
        lines.add("Record ID,Date,Salesman,Destination,Amount,Commission,Status");
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lines.add(String.join(",",
                        String.valueOf(rs.getInt("record_id")),
                        String.valueOf(rs.getDate("date")),
                        text(rs.getString("username")),
                        text(rs.getString("location")),
                        number(rs.getDouble("amount")),
                        number(rs.getDouble("commission")),
                        text(rs.getString("status"))));
            }
        }
        Files.write(file, lines);
    }

    /** One row per salesman, ranked by total sales, with the goal bonus included. Overwrites the file. */
    public static void exportCommissionCsv(Path file, CommissionCalculator calculator)
            throws SQLException, IOException {
        List<String> lines = new ArrayList<>();
        lines.add("Rank,Salesman,Deals,Total Sales,Average Deal,Goal,Attainment %,Remaining,Commission");
        int rank = 0;
        for (SalesmanPerformance p : leaderboard(calculator, SalesmanPerformance::totalSales)) {
            lines.add(String.join(",",
                    String.valueOf(++rank),
                    text(p.username()),
                    String.valueOf(p.dealCount()),
                    number(p.totalSales()),
                    number(p.averageDeal()),
                    number(p.progress().salesGoal()),
                    number(p.goalAttainment()),
                    number(p.progress().remaining()),
                    number(p.commission())));
        }
        Files.write(file, lines);
    }

    /** Locale.ROOT keeps the decimal separator a dot, so it can't clash with the comma delimiter. */
    private static String number(double value) {
        return String.format(Locale.ROOT, "%.2f", value);
    }

    /** Quotes the value; the leading apostrophe stops spreadsheets from running it as a formula. */
    private static String text(String value) {
        String safe = !value.isEmpty() && "=+-@\t\r".indexOf(value.charAt(0)) >= 0 ? "'" + value : value;
        return "\"" + safe.replace("\"", "\"\"") + "\"";
    }
}
