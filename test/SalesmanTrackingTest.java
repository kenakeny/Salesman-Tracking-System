import Controller.AdminInteraction;
import Controller.SalesmanInteraction;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;
import salesmantrackingg22.CommissionCalculator;
import salesmantrackingg22.DBConnection;
import salesmantrackingg22.Destination;
import salesmantrackingg22.GoalProgress;
import salesmantrackingg22.InputValidator;
import salesmantrackingg22.SalesAnalytics;
import salesmantrackingg22.SalesAnalytics.DestinationSales;
import salesmantrackingg22.SalesAnalytics.SalesmanPerformance;
import salesmantrackingg22.SalesRecord;
import salesmantrackingg22.SchemaInitializer;

/**
 * Self-contained tests against an embedded Derby database in a temp directory.
 * Exits with 0 if everything passes and 1 otherwise. Does not need java -ea.
 */
public class SalesmanTrackingTest {

    private static final LocalDate TODAY = LocalDate.now();
    private static final String FORMULA_NAME = "=SUM(1,\"x\")";

    private static int checks;

    public static void main(String[] args) throws IOException {
        Path dir = Files.createTempDirectory("salesman-test");
        System.setProperty("derby.system.home", dir.toString()); // also where derby.log goes
        System.setProperty(DBConnection.URL_PROPERTY, "jdbc:derby:testdb;create=true");

        boolean passed = false;
        try {
            testValidation();
            testCommissionAndGoalMath();
            testDatabase(dir);
            passed = true;
            System.out.println("PASS: " + checks + " checks");
        } catch (Throwable t) {
            System.out.println("FAIL after " + checks + " passed checks");
            t.printStackTrace();
        } finally {
            shutdownDerby();
            deleteRecursively(dir);
        }
        System.exit(passed ? 0 : 1);
    }

    private static void testValidation() {
        checkClose(0, InputValidator.nonNegative(0, "x"), "zero is allowed");
        checkClose(100, InputValidator.percentage(100, "x"), "100% is allowed");
        checkThrows(IllegalArgumentException.class, () -> InputValidator.nonNegative(-0.01, "x"));
        checkThrows(IllegalArgumentException.class, () -> InputValidator.nonNegative(Double.NaN, "x"));
        checkThrows(IllegalArgumentException.class, () -> InputValidator.nonNegative(Double.POSITIVE_INFINITY, "x"));
        checkThrows(IllegalArgumentException.class, () -> InputValidator.percentage(100.01, "x"));
        checkThrows(IllegalArgumentException.class, () -> InputValidator.required("  ", "x"));
    }

    private static void testCommissionAndGoalMath() {
        GoalProgress below = new GoalProgress(750, 1000);
        check(!below.goalMet(), "750 of 1000 is not met");
        checkClose(250, below.remaining(), "remaining");
        checkClose(75, below.completionPercent(), "completion");

        GoalProgress exact = new GoalProgress(1000, 1000);
        check(exact.goalMet(), "exactly reaching the goal meets it");
        checkClose(0, exact.remaining(), "nothing remains at the goal");

        GoalProgress above = new GoalProgress(1500, 1000);
        checkClose(0, above.remaining(), "remaining is never negative");
        checkClose(150, above.completionPercent(), "completion can exceed 100");

        GoalProgress noGoal = new GoalProgress(500, 0);
        check(!noGoal.goalMet(), "no goal is never met");
        checkClose(0, noGoal.completionPercent(), "no goal does not divide by zero");

        CommissionCalculator calculator = new CommissionCalculator(10, 5);
        checkClose(75, calculator.calculate(below), "base rate below the goal");
        checkClose(150, calculator.calculate(exact), "bonus applies at the goal");
        checkClose(225, calculator.calculate(above), "bonus applies to all sales");
        checkClose(50, calculator.calculate(noGoal), "no bonus without a goal");
        checkClose(3.33, calculator.baseCommission(33.33), "rounded to cents");

        checkThrows(IllegalArgumentException.class, () -> new CommissionCalculator(-1, 0));
        checkThrows(IllegalArgumentException.class, () -> new CommissionCalculator(60, 50));
        checkThrows(IllegalArgumentException.class, () -> new GoalProgress(-1, 0));
        checkClose(10, new SalesRecord(TODAY, 200, 1).calculateComission(), "record commission at the default rate");
    }

    private static void testDatabase(Path dir) throws Exception {
        SchemaInitializer.initialize();
        check(!SchemaInitializer.hasAdmin(), "a new database has no admin");
        SchemaInitializer.createAdmin("root", "secret");
        SchemaInitializer.initialize();
        check(SchemaInitializer.hasAdmin(), "initializing again keeps the data");

        AdminInteraction admin = new AdminInteraction();
        check(!admin.verifyLogin("root", "wrong"), "wrong password");
        check(!admin.verifyLogin("' OR '1'='1", "' OR '1'='1"), "SQL injection does not log in");
        check(admin.verifyLogin("root", "secret"), "admin login");

        check(admin.createNewSalesman("alice", "a", 1), "create alice");
        check(admin.createNewSalesman("bob", "b", 2000), "create bob");
        check(admin.createNewSalesman(FORMULA_NAME, "c", 0), "quotes in a name are stored literally");
        checkThrows(IllegalArgumentException.class, () -> admin.createNewSalesman("dave", "d", -1));
        for (String location : List.of("Cairo", "Giza", "Luxor")) {
            check(admin.createNewDestination(location), "create " + location);
        }
        check(admin.assignSalesmanToDestination("alice", "Cairo"), "assign alice to Cairo");
        check(admin.assignSalesmanToDestination("alice", "Giza"), "assign alice to Giza");
        check(admin.assignSalesmanToDestination("bob", "Giza"), "assign bob to Giza");
        check(!admin.assignSalesmanToDestination("nobody", "Giza"), "unknown salesman");

        SalesmanInteraction alice = new SalesmanInteraction();
        check(alice.getSalesRecords().isEmpty(), "no records before login");
        checkClose(0, alice.calculateTSales(), "no total before login");
        check(alice.verifyLogin("alice", "a"), "alice login");
        int aliceId = alice.getSalesman().getSalesmanID();

        check(admin.SetGoal(aliceId, 1000), "set goal");
        check(!admin.SetGoal(9999, 1000), "set goal of an unknown salesman");
        checkThrows(IllegalArgumentException.class, () -> admin.SetGoal(aliceId, -5));
        check(alice.verifyLogin("alice", "a"), "alice login again");
        checkClose(1000, alice.getSalesman().getSalesGoal(), "the new goal was saved");

        SalesmanInteraction bob = new SalesmanInteraction();
        check(bob.verifyLogin("bob", "b"), "bob login");

        List<Destination> destinations = alice.displayDestination();
        checkEquals(List.of("Cairo", "Giza"),
                destinations.stream().map(Destination::getLocation).toList(), "alice's destinations");
        int cairo = destinations.get(0).getDestinationID();
        int giza = destinations.get(1).getDestinationID();

        testSales(admin, alice, bob, cairo, giza);
        testReports(admin, aliceId, giza);
        testAnalytics();
        testCsv(dir);
    }

    /** Leaves alice with 600 in Cairo (commission paid) and 500 in Giza, and bob with 1500 in Giza. */
    private static void testSales(AdminInteraction admin, SalesmanInteraction alice, SalesmanInteraction bob,
            int cairo, int giza) throws SQLException {
        int aliceSale = alice.AddSale(TODAY, 600, cairo);
        alice.AddSale(TODAY, 500, giza);
        int bobSale = bob.AddSale(TODAY, 1500, giza);

        List<SalesRecord> records = alice.getSalesRecords();
        checkEquals(2, records.size(), "alice only sees her own sales");
        checkEquals(aliceSale, records.get(0).getRecordID(), "record ID");
        checkEquals(TODAY, records.get(0).getDate(), "record date");
        checkEquals(cairo, records.get(0).getDestinationID(), "record destination");
        checkClose(600, records.get(0).getAmount(), "record amount");
        checkClose(1100, alice.calculateTSales(), "alice's total");
        check(alice.getGoalProgress().goalMet(), "alice met her goal");
        checkClose(500, bob.getGoalProgress().remaining(), "bob's remaining");

        checkThrows(IllegalArgumentException.class, () -> alice.AddSale(TODAY, -1, cairo));
        checkThrows(SQLException.class, () -> alice.AddSale(TODAY, 10, 9999));
        checkEquals(2, alice.getSalesRecords().size(), "failed sales are not stored");

        check(admin.payCommission(aliceSale), "pay a commission");
        check(!admin.payCommission(aliceSale), "a commission is not paid twice");
        checkEquals(1L, alice.displayCommissions().stream().filter(c -> c.endsWith("PAID")).count(),
                "only the chosen commission is paid");
        check(bob.displayCommissions().get(0).endsWith("PENDING"), "bob's commission is still pending");

        check(bob.editSale(bobSale, TODAY, 1600, giza), "edit own sale");
        checkClose(1600, bob.calculateTSales(), "edited total");
        check(bob.displayCommissions().get(0).contains("Commission Amount: 80.0"), "the commission follows the edit");
        check(bob.editSale(bobSale, TODAY, 1500, giza), "edit back");

        check(!bob.editSale(aliceSale, TODAY, 1, giza), "cannot edit another salesman's sale");
        check(!bob.removeSale(aliceSale), "cannot remove another salesman's sale");
        checkClose(1100, alice.calculateTSales(), "alice's sales are untouched");
        checkEquals(2, alice.displayCommissions().size(), "alice's commissions are untouched");

        check(bob.removeSale(bob.AddSale(TODAY, 10, giza)), "remove own sale");
        checkClose(1500, bob.calculateTSales(), "total after removal");
        checkEquals(1, bob.displayCommissions().size(), "the commission is removed with its sale");

        checkEquals(3, admin.viewAllSales().length, "admin sees all sales");
        check(admin.UpdateCommissionRulesFrame(100, 200, 300, 1, 2, 3), "update rules");
        checkThrows(IllegalArgumentException.class, () -> admin.UpdateCommissionRulesFrame(300, 200, 100, 1, 2, 3));
    }

    private static void testReports(AdminInteraction admin, int aliceId, int giza) throws SQLException {
        check(admin.generateSalesmanReport("" + aliceId, "Salesman", TODAY, 0), "salesman report");
        String[] salesman = admin.ViewReport("Salesman", TODAY.toString()).get(0);
        checkEquals("1100.0", salesman[2], "the report includes today's sales");
        checkEquals("55.0", salesman[3], "salesman report commission");

        check(admin.generateSalesmanReport("" + giza, "Destination", TODAY, 1), "destination report");
        String[] destination = admin.ViewReport("Destination", TODAY.toString()).get(0);
        checkEquals("2000.0", destination[2], "destination report sales");
        checkEquals("100.0", destination[3], "destination report commission");
    }

    private static void testAnalytics() throws SQLException {
        CommissionCalculator calculator = CommissionCalculator.DEFAULT;
        List<SalesmanPerformance> byTotal = SalesAnalytics.leaderboard(calculator, SalesmanPerformance::totalSales);
        checkEquals(List.of("bob", "alice", FORMULA_NAME),
                byTotal.stream().map(SalesmanPerformance::username).toList(), "ranked by total sales");
        SalesmanPerformance alice = byTotal.get(1);
        checkEquals(2, alice.dealCount(), "deal count");
        checkClose(550, alice.averageDeal(), "average deal");
        checkClose(110, alice.goalAttainment(), "goal attainment");
        checkClose(77, alice.commission(), "5% + 2% of 1100, goal met");
        checkClose(75, byTotal.get(0).commission(), "5% of 1500, goal missed");
        checkClose(0, byTotal.get(2).averageDeal(), "average deal without sales");

        checkEquals("alice", SalesAnalytics.leaderboard(calculator, SalesmanPerformance::goalAttainment)
                .get(0).username(), "ranked by goal attainment");
        checkEquals("bob", SalesAnalytics.leaderboard(calculator, SalesmanPerformance::averageDeal)
                .get(0).username(), "ranked by average deal");

        checkEquals(List.of(new DestinationSales("Giza", 2, 2000), new DestinationSales("Cairo", 1, 600),
                new DestinationSales("Luxor", 0, 0)), SalesAnalytics.destinationBreakdown(), "destination breakdown");
    }

    private static void testCsv(Path dir) throws SQLException, IOException {
        Path sales = dir.resolve("sales.csv");
        SalesAnalytics.exportSalesCsv(sales);
        List<String> lines = Files.readAllLines(sales);
        checkEquals(4, lines.size(), "header and three sales");
        checkEquals("Record ID,Date,Salesman,Destination,Amount,Commission,Status", lines.get(0), "sales header");
        checkEquals("1," + TODAY + ",\"alice\",\"Cairo\",600.00,30.00,\"PAID\"", lines.get(1), "sales row");

        Path commissions = dir.resolve("commissions.csv");
        SalesAnalytics.exportCommissionCsv(commissions, CommissionCalculator.DEFAULT);
        checkEquals(List.of(
                "Rank,Salesman,Deals,Total Sales,Average Deal,Goal,Attainment %,Remaining,Commission",
                "1,\"bob\",1,1500.00,1500.00,2000.00,75.00,500.00,75.00",
                "2,\"alice\",2,1100.00,550.00,1000.00,110.00,0.00,77.00",
                "3,\"'=SUM(1,\"\"x\"\")\",0,0.00,0.00,0.00,0.00,0.00,0.00"),
                Files.readAllLines(commissions), "commission report, with the formula neutralized");
    }

    // --- helpers ---

    private interface Action {
        void run() throws Exception;
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
        checks++;
    }

    private static void checkEquals(Object expected, Object actual, String message) {
        check(expected.equals(actual), message + ": expected " + expected + " but got " + actual);
    }

    private static void checkClose(double expected, double actual, String message) {
        check(Math.abs(expected - actual) < 1e-9, message + ": expected " + expected + " but got " + actual);
    }

    private static void checkThrows(Class<? extends Exception> type, Action action) {
        try {
            action.run();
        } catch (Exception e) {
            check(type.isInstance(e), "expected " + type.getSimpleName() + " but got " + e);
            return;
        }
        throw new AssertionError("expected " + type.getSimpleName());
    }

    /** Releases the database files so that Windows can delete them. */
    private static void shutdownDerby() {
        try {
            DriverManager.getConnection("jdbc:derby:;shutdown=true");
        } catch (SQLException e) {
            // Derby always reports a shutdown as an exception (XJ015)
        }
    }

    private static void deleteRecursively(Path dir) throws IOException {
        try (Stream<Path> paths = Files.walk(dir)) {
            for (Path path : paths.sorted(Comparator.reverseOrder()).toList()) {
                Files.delete(path);
            }
        }
    }
}
