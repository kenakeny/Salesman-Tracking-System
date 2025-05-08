    /*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package GUIpackage;
import Controller.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.sql.*;
    public class viewAllSales extends JFrame {
private AdminInteraction adminInteraction;

public viewAllSales(AdminInteraction adminInteraction) {
    initComponents();
    UITheme.styleFrame(this, "All Sales");
    this.adminInteraction = adminInteraction;

            String[] columnNames = {"Record ID", "Date", "Amount", "Salesman", "Status"};

        // DefaultTableModel with columns
        DefaultTableModel model = new DefaultTableModel(columnNames, 0);
        jTable1.setModel(model);  // Assuming jTable1 is your JTable
            String[] data = adminInteraction.viewAllSales();

            if (data == null) {
                JOptionPane.showMessageDialog(null, "No sales records found.");
            } else {
                // Loop through the data and add each record to the table
                for (String row : data) {
                    String[] parts = row.split(", "); // Split each row into its components
                    model.addRow(parts); // Add the row to the model
                }
            }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "Record ID", "Salesman", "Destination", "Amount", "Date"
            }
        ));
        jScrollPane1.setViewportView(jTable1);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 537, Short.MAX_VALUE)
                .addGap(40, 40, 40))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 365, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    
    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable jTable1;
    // End of variables declaration//GEN-END:variables
}
