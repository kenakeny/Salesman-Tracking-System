/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package salesmantrackingg22;
import GUIpackage.UITheme;
import GUIpackage.chooseType;
import java.sql.SQLException;
import javax.swing.JOptionPane;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
/**
 *
 * @author user
 */
public class Main {

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        UITheme.install(); // first, so that the dialogs below are themed too
        try {
            SchemaInitializer.initialize();
            if (!SchemaInitializer.hasAdmin() && !createFirstAdmin()) {
                return;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "Cannot open the database: " + e.getMessage(),
                    "Database error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        java.awt.EventQueue.invokeLater(() -> new chooseType().setVisible(true));
    }

    /** @return false if the user cancelled */
    private static boolean createFirstAdmin() throws SQLException {
        JTextField username = new JTextField();
        JPasswordField password = new JPasswordField();
        Object[] form = {"There is no administrator yet. Create one:", "Username", username, "Password", password};
        while (JOptionPane.showConfirmDialog(null, form, "First run", JOptionPane.OK_CANCEL_OPTION)
                == JOptionPane.OK_OPTION) {
            try {
                SchemaInitializer.createAdmin(username.getText().trim(), new String(password.getPassword()));
                return true;
            } catch (IllegalArgumentException e) {
                JOptionPane.showMessageDialog(null, e.getMessage());
            }
        }
        return false;
    }
}
