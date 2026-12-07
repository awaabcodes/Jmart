import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.awt.Component;

/** Small helpers so the screens don't repeat the same code. */
public class UiUtil {
    /** A table model whose cells can't be edited by clicking on them. */
    public static DefaultTableModel tableModel(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    public static JTable table(DefaultTableModel model) {
        JTable t = new JTable(model);
        t.setRowHeight(24);
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        return t;
    }

    public static String money(double v) {
        return String.format("$%.2f", v);
    }

    public static void error(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public static void info(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "J-Mart", JOptionPane.INFORMATION_MESSAGE);
    }

    /** Returns null if the text is not a valid number. */
    public static Double parseDouble(String s) {
        try {
            return Double.parseDouble(s.trim());
        } catch (Exception e) {
            return null;
        }
    }

    public static Integer parseInt(String s) {
        try {
            return Integer.parseInt(s.trim());
        } catch (Exception e) {
            return null;
        }
    }

    /** Pops up a box asking for a whole number. Returns null if cancelled or invalid. */
    public static Integer askInt(Component parent, String message) {
        String input = JOptionPane.showInputDialog(parent, message);
        return input == null ? null : parseInt(input);
    }
}
