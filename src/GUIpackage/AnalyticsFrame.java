package GUIpackage;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.sql.SQLException;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.function.ToDoubleFunction;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import salesmantrackingg22.CommissionCalculator;
import salesmantrackingg22.SalesAnalytics;
import salesmantrackingg22.SalesAnalytics.DestinationSales;
import salesmantrackingg22.SalesAnalytics.SalesmanPerformance;

/** Hand-coded admin screen for KPIs, leaderboard rankings, destination totals, and CSV exports. */
public class AnalyticsFrame extends JFrame {

    private static final CommissionCalculator CALCULATOR = CommissionCalculator.DEFAULT;
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm:ss");

    private final JLabel totalSalesValue = kpiValueLabel();
    private final JLabel totalSalesSub = kpiSubLabel();
    private final JLabel activeSalesmenValue = kpiValueLabel();
    private final JLabel activeSalesmenSub = kpiSubLabel();
    private final JLabel avgAttainmentValue = kpiValueLabel();
    private final JLabel avgAttainmentSub = kpiSubLabel();
    private final JLabel totalCommissionValue = kpiValueLabel();
    private final JLabel totalCommissionSub = kpiSubLabel();

    private final JComboBox<String> rankByCombo = new JComboBox<>(
            new String[]{"Total Sales", "Goal Attainment %", "Average Deal"});
    private final JTable leaderboardTable = new JTable();
    private final JTable destinationTable = new JTable();
    private final JLabel destinationSummaryLabel = new JLabel(" ");
    private final JLabel statusLabel = new JLabel(" ");

    public AnalyticsFrame() {
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setTitle("Analytics & Leaderboard - Salesman Tracking System");
        setMinimumSize(new Dimension(880, 560));

        JPanel root = new JPanel(new BorderLayout(0, 14));
        root.setBackground(UITheme.PAGE);

        String subtitle = String.format(
                "Company-wide sales performance, destination totals & CSV exports (%.0f%% base + %.0f%% goal bonus)",
                CALCULATOR.baseRate(), CALCULATOR.bonusRate());
        root.add(UITheme.headerBar("Analytics & Leaderboard", subtitle, null), BorderLayout.NORTH);

        JPanel content = new JPanel(new BorderLayout(0, 14));
        content.setOpaque(false);
        content.setBorder(BorderFactory.createEmptyBorder(0, 18, 0, 18));
        content.add(buildKpiRow(), BorderLayout.NORTH);
        content.add(buildTabs(), BorderLayout.CENTER);
        root.add(content, BorderLayout.CENTER);

        root.add(buildFooter(), BorderLayout.SOUTH);
        setContentPane(root);

        rankByCombo.addActionListener(e -> refreshLeaderboard());
        refreshData();

        setSize(980, 640);
        setLocationRelativeTo(null);
    }

    private JPanel buildKpiRow() {
        JPanel row = new JPanel(new GridLayout(1, 4, 12, 0));
        row.setOpaque(false);
        row.add(kpiCard("TOTAL SALES", totalSalesValue, totalSalesSub, UITheme.NAVY));
        row.add(kpiCard("ACTIVE SALESMEN", activeSalesmenValue, activeSalesmenSub, UITheme.NAVY));
        row.add(kpiCard("AVG GOAL ATTAINMENT", avgAttainmentValue, avgAttainmentSub, UITheme.EMERALD));
        row.add(kpiCard("TOTAL COMMISSION", totalCommissionValue, totalCommissionSub, UITheme.EMERALD));
        return row;
    }

    private JPanel kpiCard(String heading, JLabel valueLabel, JLabel subLabel, Color accent) {
        JPanel card = UITheme.card(new BorderLayout(0, 4));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(3, 0, 0, 0, accent),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(UITheme.BORDER),
                        BorderFactory.createEmptyBorder(10, 14, 10, 14))));

        JLabel title = new JLabel(heading);
        title.setFont(UITheme.font(Font.BOLD, 11));
        title.setForeground(UITheme.MUTED);

        card.add(title, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        card.add(subLabel, BorderLayout.SOUTH);
        return card;
    }

    private JTabbedPane buildTabs() {
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(UITheme.font(Font.BOLD, 12));
        tabs.addTab("Salesman Leaderboard", buildLeaderboardTab());
        tabs.addTab("Destination Breakdown", buildDestinationTab());
        return tabs;
    }

    private JPanel buildLeaderboardTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(UITheme.SURFACE);
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel toolbar = new JPanel(new GridBagLayout());
        toolbar.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(0, 0, 0, 8);
        gbc.anchor = GridBagConstraints.WEST;

        JLabel rankLabel = new JLabel("Rank by:");
        rankLabel.setFont(UITheme.font(Font.BOLD, 12));
        rankLabel.setForeground(UITheme.TEXT);
        toolbar.add(rankLabel, gbc);

        rankByCombo.setFont(UITheme.font(Font.PLAIN, 12));
        gbc.gridx = 1;
        toolbar.add(rankByCombo, gbc);

        JLabel note = new JLabel("Includes salesmen with no sales. Bonus applies to all sales once goal is met.");
        note.setFont(UITheme.font(Font.PLAIN, 11));
        note.setForeground(UITheme.MUTED);
        gbc.gridx = 2;
        gbc.weightx = 1.0;
        gbc.anchor = GridBagConstraints.EAST;
        toolbar.add(note, gbc);

        UITheme.styleTable(leaderboardTable);
        JScrollPane scroll = new JScrollPane(leaderboardTable);
        scroll.setBorder(BorderFactory.createLineBorder(UITheme.BORDER));
        scroll.getViewport().setBackground(UITheme.SURFACE);

        panel.add(toolbar, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildDestinationTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(UITheme.SURFACE);
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        UITheme.styleTable(destinationTable);
        destinationTable.setAutoCreateRowSorter(true);
        JScrollPane scroll = new JScrollPane(destinationTable);
        scroll.setBorder(BorderFactory.createLineBorder(UITheme.BORDER));
        scroll.getViewport().setBackground(UITheme.SURFACE);

        destinationSummaryLabel.setFont(UITheme.font(Font.PLAIN, 12));
        destinationSummaryLabel.setForeground(UITheme.MUTED);
        destinationSummaryLabel.setHorizontalAlignment(SwingConstants.RIGHT);

        panel.add(scroll, BorderLayout.CENTER);
        panel.add(destinationSummaryLabel, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildFooter() {
        JPanel footer = new JPanel(new BorderLayout(12, 0));
        footer.setBackground(UITheme.PAGE);
        footer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, UITheme.BORDER),
                BorderFactory.createEmptyBorder(10, 18, 12, 18)));

        statusLabel.setFont(UITheme.font(Font.PLAIN, 12));
        statusLabel.setForeground(UITheme.MUTED);
        footer.add(statusLabel, BorderLayout.WEST);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);

        JButton refreshBtn = new JButton("Refresh");
        UITheme.styleSecondaryButton(refreshBtn);
        refreshBtn.addActionListener(e -> refreshData());

        JButton exportSalesBtn = new JButton("Export Sales CSV");
        UITheme.stylePrimaryButton(exportSalesBtn);
        exportSalesBtn.addActionListener(e -> exportCsv("sales-report.csv", "Export Sales CSV",
                SalesAnalytics::exportSalesCsv));

        JButton exportCommBtn = new JButton("Export Commissions CSV");
        UITheme.stylePrimaryButton(exportCommBtn);
        exportCommBtn.addActionListener(e -> exportCsv("commissions-report.csv", "Export Commissions CSV",
                path -> SalesAnalytics.exportCommissionCsv(path, CALCULATOR)));

        JButton closeBtn = new JButton("Close");
        UITheme.styleSecondaryButton(closeBtn);
        closeBtn.addActionListener(e -> dispose());

        actions.add(refreshBtn);
        actions.add(exportSalesBtn);
        actions.add(exportCommBtn);
        actions.add(closeBtn);
        footer.add(actions, BorderLayout.EAST);
        return footer;
    }

    private ToDoubleFunction<SalesmanPerformance> selectedMetric() {
        int index = rankByCombo.getSelectedIndex();
        return switch (index) {
            case 1 -> SalesmanPerformance::goalAttainment;
            case 2 -> SalesmanPerformance::averageDeal;
            default -> SalesmanPerformance::totalSales;
        };
    }

    private void refreshData() {
        try {
            List<SalesmanPerformance> board = SalesAnalytics.leaderboard(CALCULATOR, selectedMetric());
            List<DestinationSales> destinations = SalesAnalytics.destinationBreakdown();
            updateKpis(board);
            populateLeaderboard(board);
            populateDestinations(destinations);
            statusLabel.setForeground(UITheme.MUTED);
            statusLabel.setText("Last refreshed at " + LocalTime.now().format(TIME_FMT));
        } catch (SQLException e) {
            e.printStackTrace();
            showError("Could not load analytics data: " + e.getMessage());
        }
    }

    private void refreshLeaderboard() {
        try {
            List<SalesmanPerformance> board = SalesAnalytics.leaderboard(CALCULATOR, selectedMetric());
            updateKpis(board);
            populateLeaderboard(board);
            statusLabel.setForeground(UITheme.MUTED);
            statusLabel.setText("Ranked by " + rankByCombo.getSelectedItem()
                    + " at " + LocalTime.now().format(TIME_FMT));
        } catch (SQLException e) {
            e.printStackTrace();
            showError("Could not refresh leaderboard: " + e.getMessage());
        }
    }

    private void updateKpis(List<SalesmanPerformance> board) {
        double totalSales = 0;
        int totalDeals = 0;
        int activeSalesmen = 0;
        double attainmentSum = 0;
        int withGoalCount = 0;
        double totalCommission = 0;
        int goalMetCount = 0;

        for (SalesmanPerformance p : board) {
            totalSales += p.totalSales();
            totalDeals += p.dealCount();
            if (p.dealCount() > 0) {
                activeSalesmen++;
            }
            if (p.progress().salesGoal() > 0) {
                attainmentSum += p.goalAttainment();
                withGoalCount++;
            }
            if (p.progress().goalMet()) {
                goalMetCount++;
            }
            totalCommission += p.commission();
        }

        totalSalesValue.setText(String.format("$%,.2f", totalSales));
        totalSalesSub.setText(totalDeals + (totalDeals == 1 ? " deal recorded" : " deals recorded"));

        activeSalesmenValue.setText(String.valueOf(activeSalesmen));
        activeSalesmenSub.setText("of " + board.size() + (board.size() == 1 ? " salesman" : " salesmen"));

        if (withGoalCount == 0) {
            avgAttainmentValue.setText("N/A");
            avgAttainmentSub.setText("No goals set");
        } else {
            avgAttainmentValue.setText(String.format("%.1f%%", attainmentSum / withGoalCount));
            avgAttainmentSub.setText(withGoalCount + " with goal set");
        }

        totalCommissionValue.setText(String.format("$%,.2f", totalCommission));
        totalCommissionSub.setText(goalMetCount + " met goal (+2% bonus)");
    }

    private void populateLeaderboard(List<SalesmanPerformance> board) {
        Class<?>[] types = {
            Integer.class, String.class, Integer.class, Double.class, Double.class,
            Double.class, Double.class, Double.class, Double.class, String.class
        };
        DefaultTableModel model = readOnlyModel(new String[]{
            "Rank", "Salesman", "Deals", "Total Sales ($)", "Avg Deal ($)",
            "Goal ($)", "Attainment %", "Remaining ($)", "Commission ($)", "Status"
        }, types);

        int rank = 0;
        for (SalesmanPerformance p : board) {
            String status = p.progress().salesGoal() == 0 ? "No Goal"
                    : (p.progress().goalMet() ? "Goal Met" : "In Progress");
            model.addRow(new Object[]{
                ++rank,
                p.username(),
                p.dealCount(),
                p.totalSales(),
                p.averageDeal(),
                p.progress().salesGoal(),
                p.goalAttainment(),
                p.progress().remaining(),
                p.commission(),
                status
            });
        }
        leaderboardTable.setModel(model);
        leaderboardTable.getColumnModel().getColumn(0).setPreferredWidth(48);
        leaderboardTable.getColumnModel().getColumn(1).setPreferredWidth(120);
        leaderboardTable.getColumnModel().getColumn(2).setPreferredWidth(54);
        leaderboardTable.getColumnModel().getColumn(9).setPreferredWidth(88);
    }

    private void populateDestinations(List<DestinationSales> destinations) {
        double grandTotal = 0;
        for (DestinationSales d : destinations) {
            grandTotal += d.totalSales();
        }
        Class<?>[] types = {Integer.class, String.class, Integer.class, Double.class, Double.class};
        DefaultTableModel model = readOnlyModel(new String[]{
            "Rank", "Destination", "Deals", "Total Sales ($)", "Share %"
        }, types);

        int rank = 0;
        for (DestinationSales d : destinations) {
            double share = grandTotal == 0 ? 0 : d.totalSales() / grandTotal * 100.0;
            model.addRow(new Object[]{
                ++rank,
                d.location(),
                d.dealCount(),
                d.totalSales(),
                share
            });
        }
        destinationTable.setModel(model);
        destinationTable.getColumnModel().getColumn(0).setPreferredWidth(55);
        destinationTable.getColumnModel().getColumn(1).setPreferredWidth(220);
        destinationSummaryLabel.setText(String.format("%d destination%s  |  Total sales: $%,.2f",
                destinations.size(), destinations.size() == 1 ? "" : "s", grandTotal));
    }

    @FunctionalInterface
    private interface CsvExporter {
        void write(Path path) throws SQLException, IOException;
    }

    private void exportCsv(String defaultFileName, String dialogTitle, CsvExporter exporter) {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle(dialogTitle);
        chooser.setFileFilter(new FileNameExtensionFilter("CSV files (*.csv)", "csv"));
        chooser.setSelectedFile(new File(defaultFileName));

        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File file = chooser.getSelectedFile();
        if (!file.getName().toLowerCase().endsWith(".csv")) {
            file = new File(file.getParentFile(), file.getName() + ".csv");
        }
        try {
            exporter.write(file.toPath());
            statusLabel.setForeground(UITheme.EMERALD);
            statusLabel.setText("Exported: " + file.getName());
            JOptionPane.showMessageDialog(this, "CSV exported successfully to:\n" + file.getAbsolutePath(),
                    "Export Complete", JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException | IOException e) {
            e.printStackTrace();
            showError("Export failed: " + e.getMessage());
        }
    }

    private void showError(String message) {
        statusLabel.setForeground(new Color(185, 28, 28));
        statusLabel.setText(message);
        JOptionPane.showMessageDialog(this, message, "Analytics Error", JOptionPane.ERROR_MESSAGE);
    }

    private static DefaultTableModel readOnlyModel(String[] columns, Class<?>[] types) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                return types[columnIndex];
            }
        };
    }

    private static JLabel kpiValueLabel() {
        JLabel label = new JLabel("-");
        label.setFont(UITheme.font(Font.BOLD, 22));
        label.setForeground(UITheme.TEXT);
        return label;
    }

    private static JLabel kpiSubLabel() {
        JLabel label = new JLabel(" ");
        label.setFont(UITheme.font(Font.PLAIN, 11));
        label.setForeground(UITheme.MUTED);
        return label;
    }
}
