package eg.cyintell.is421.ui;

import java.awt.Component;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.Date;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

/** Small shared helpers for the Swing screens. */
public final class Ui {

    private Ui() {
    }

    public static JPanel form() {
        return new JPanel(new GridBagLayout());
    }

    /** Place a component in the form grid; odd columns stretch, even columns are labels. */
    public static void cell(JPanel form, int x, int y, JComponent comp) {
        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = x;
        gc.gridy = y;
        gc.anchor = GridBagConstraints.WEST;
        gc.insets = new Insets(3, 4, 3, 6);
        boolean stretch = (x % 2 == 1);
        gc.weightx = stretch ? 1 : 0;
        gc.fill = stretch ? GridBagConstraints.HORIZONTAL : GridBagConstraints.NONE;
        form.add(comp, gc);
    }

    public static void label(JPanel form, int x, int y, String text) {
        cell(form, x, y, new JLabel(text));
    }

    public static JTextField field(int columns) {
        JTextField f = new JTextField(columns);
        return f;
    }

    public static void widths(javax.swing.JTable table, int... widths) {
        for (int i = 0; i < widths.length && i < table.getColumnModel().getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
    }

    public static void fill(DefaultTableModel model, List<Object[]> rows) {
        model.setRowCount(0);
        for (Object[] row : rows) {
            model.addRow(row);
        }
    }

    public static String money(double value) {
        return String.format(Locale.US, "%,.2f", value);
    }

    public static String moneyFull(double value) {
        return String.format(Locale.US, "%,.2f EGP", value);
    }

    public static Date parseDate(String text) {
        if (text == null || text.trim().isEmpty()) {
            return null;
        }
        try {
            return Date.valueOf(text.trim());
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Date must be written as yyyy-mm-dd, got: " + text);
        }
    }

    public static String dateText(java.util.Date date) {
        if (date == null) {
            return "";
        }
        return new SimpleDateFormat("yyyy-MM-dd").format(date);
    }

    public static double parseMoney(String text) {
        try {
            return Double.parseDouble(text.trim().replace(",", ""));
        } catch (RuntimeException ex) {
            throw new IllegalArgumentException("Amount must be a number, got: " + text);
        }
    }

    public static void info(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Cyintell", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void error(Component parent, Throwable t) {
        String msg = t.getMessage();
        if (msg == null || msg.isEmpty()) {
            msg = t.getClass().getSimpleName();
        }
        JOptionPane.showMessageDialog(parent, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public static boolean confirm(Component parent, String message) {
        return JOptionPane.showConfirmDialog(parent, message, "Please confirm",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }
}
