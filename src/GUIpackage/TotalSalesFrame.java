package GUIpackage;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */

import salesmantrackingg22.CommissionCalculator;
import salesmantrackingg22.GoalProgress;
import salesmantrackingg22.SalesRecord;
import Controller.*;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;

public class TotalSalesFrame extends javax.swing.JFrame {
    private double totalSales;
    private List<SalesRecord> salesRecords;
    private int salesmanID;
    private SalesmanInteraction salesmanInteraction;

    public TotalSalesFrame(double totalSales, SalesmanInteraction salesmanInteraction) {
        this.totalSales = totalSales;
        this.salesmanInteraction = salesmanInteraction;
        this.salesRecords = salesmanInteraction.getSalesRecords();
        this.salesmanID = salesmanInteraction.getSalesman() != null ? salesmanInteraction.getSalesman().getSalesmanID() : 0;
        if (this.salesmanID == 0) {
            JOptionPane.showMessageDialog(this, "No salesman logged in.", "Warning", JOptionPane.WARNING_MESSAGE);
        }
        initComponents();
        UITheme.styleFrame(this, "Total Sales & Goal Progress");
        displayTotalSales();
        displayBreakdown();

        JPanel page = new JPanel(new BorderLayout());
        page.setBackground(UITheme.PAGE);
        page.add(getContentPane(), BorderLayout.CENTER);
        page.add(createSummary(salesmanInteraction.getGoalProgress()), BorderLayout.EAST);
        setContentPane(page);
        UITheme.packAndCenter(this);
    }

    /** Goal progress and commission tiers, shown next to the generated form. */
    private static JPanel createSummary(GoalProgress progress) {
        CommissionCalculator calculator = CommissionCalculator.DEFAULT;
        double commission = calculator.calculate(progress);
        double base = calculator.baseCommission(progress.totalSales());
        boolean hasGoal = progress.salesGoal() > 0;

        JPanel card = UITheme.card(new GridBagLayout());
        addHeading(card, "Goal Progress");
        addRow(card, "Sales goal", hasGoal ? money(progress.salesGoal()) : "No goal set", false);
        addRow(card, "Remaining to goal", hasGoal ? money(progress.remaining()) : "-", false);
        addRow(card, "Completion", hasGoal ? percent(progress) : "-", false);

        JProgressBar bar = new JProgressBar(0, 100);
        UITheme.styleProgressBar(bar);
        bar.setValue((int) Math.min(100, progress.completionPercent()));
        bar.setStringPainted(true);
        bar.setString(!hasGoal ? "No goal set" : progress.goalMet() ? "Goal reached" : percent(progress));
        addWide(card, bar, 6);

        addHeading(card, "Tiered Commission");
        addRow(card, String.format("Base (%.1f%% of sales)", calculator.baseRate()), money(base), false);
        addRow(card, String.format("Goal bonus (+%.1f%%)", calculator.bonusRate()),
                progress.goalMet() ? money(commission - base) : "Goal not met", false);
        addRow(card, "Total commission", money(commission), true);

        JPanel margin = new JPanel(new BorderLayout());
        margin.setBackground(UITheme.PAGE);
        margin.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 20));
        margin.add(card, BorderLayout.NORTH);
        return margin;
    }

    private static void addHeading(JPanel card, String text) {
        JLabel heading = new JLabel(text);
        heading.setFont(UITheme.font(Font.BOLD, 15));
        addWide(card, heading, card.getComponentCount() == 0 ? 0 : 22);
    }

    private static void addWide(JPanel card, JComponent component, int topMargin) {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridwidth = GridBagConstraints.REMAINDER;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(topMargin, 0, 6, 0);
        card.add(component, gbc);
    }

    private static void addRow(JPanel card, String name, String value, boolean emphasized) {
        JLabel nameLabel = new JLabel(name);
        nameLabel.setForeground(UITheme.MUTED);
        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(UITheme.font(Font.BOLD, emphasized ? 15 : 12));
        valueLabel.setForeground(emphasized ? UITheme.EMERALD : UITheme.TEXT);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 0, 4, 16);
        gbc.weightx = 1;
        gbc.anchor = GridBagConstraints.LINE_START;
        gbc.gridx = 0;
        card.add(nameLabel, gbc);
        gbc.insets = new Insets(4, 0, 4, 0);
        gbc.weightx = 0;
        gbc.anchor = GridBagConstraints.LINE_END;
        gbc.gridx = 1;
        card.add(valueLabel, gbc);
    }

    private static String money(double amount) {
        return String.format("$%,.2f", amount);
    }

    private static String percent(GoalProgress progress) {
        return String.format("%.1f%%", progress.completionPercent());
    }

    private void displayTotalSales() {
        totalSalesLabel.setText("Total Sales: " + money(totalSales));
    }

    private void displayBreakdown() {
        StringBuilder sb = new StringBuilder();
        for (SalesRecord record : salesRecords) {
            if (salesmanID == 0 || record.getSalesmanID() == salesmanID) {
                sb.append("Date: ").append(record.getDate())
                  .append(", Amount: $").append(String.format("%.2f", record.getAmount()))
                  .append("\n");
            }
        }
        breakdownTextArea.setText(sb.toString());
    }
        
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        totalSalesLabel = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        breakdownTextArea = new javax.swing.JTextArea();
        closeButton = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Total Sales");

        jLabel1.setFont(new java.awt.Font("Times New Roman", 1, 18)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(240, 240, 240));
        jLabel1.setText("Total Sales");

        totalSalesLabel.setFont(new java.awt.Font("Times New Roman", 0, 14)); // NOI18N
        totalSalesLabel.setForeground(new java.awt.Color(240, 240, 240));
        totalSalesLabel.setText("Total Sales: ");

        breakdownTextArea.setEditable(false);
        breakdownTextArea.setColumns(20);
        breakdownTextArea.setRows(5);
        jScrollPane1.setViewportView(breakdownTextArea);

        closeButton.setForeground(new java.awt.Color(240, 240, 240));
        closeButton.setText("Close");
        closeButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                closeButtonActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addGap(29, 29, 29)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 421, Short.MAX_VALUE)
                    .addComponent(closeButton))
                .addGap(24, 24, 24))
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(179, 179, 179)
                        .addComponent(jLabel1))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(20, 20, 20)
                        .addComponent(totalSalesLabel)))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(32, 32, 32)
                .addComponent(jLabel1)
                .addGap(32, 32, 32)
                .addComponent(totalSalesLabel)
                .addGap(18, 18, 18)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 28, Short.MAX_VALUE)
                .addComponent(closeButton)
                .addGap(17, 17, 17))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void closeButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_closeButtonActionPerformed
        this.dispose();
    }//GEN-LAST:event_closeButtonActionPerformed
       
    /**
     * @param args the command line arguments
     */
   public static void main(String args[]) {
        UITheme.install();

        java.awt.EventQueue.invokeLater(() -> {
            SalesmanInteraction si = new SalesmanInteraction();
            new TotalSalesFrame(si.calculateTSales(), si).setVisible(true);
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JTextArea breakdownTextArea;
    private javax.swing.JButton closeButton;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel totalSalesLabel;
    // End of variables declaration//GEN-END:variables
}
