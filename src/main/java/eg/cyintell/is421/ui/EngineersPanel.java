package eg.cyintell.is421.ui;

import eg.cyintell.is421.service.CyintellService;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

/** Engineer list plus an add / edit / delete form. */
public class EngineersPanel extends JPanel {

    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"ID", "Full name", "Role", "Specialization", "Certification",
                         "Monthly salary", "Hire date", "Projects"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JTable table = new JTable(model);
    private final JTextField nameField = Ui.field(22);
    private final JTextField roleField = Ui.field(22);
    private final JTextField specField = Ui.field(22);
    private final JTextField certField = Ui.field(22);
    private final JTextField salaryField = Ui.field(12);
    private final JTextField hireField = Ui.field(12);
    private final JLabel status = new JLabel(" ");

    private Long selectedId;

    public EngineersPanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        table.setRowHeight(22);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                select();
            }
        });
        Ui.widths(table, 50, 170, 190, 140, 150, 110, 90, 70);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createTitledBorder("Engineers"));
        add(scroll, BorderLayout.CENTER);
        add(buildForm(), BorderLayout.SOUTH);

        reload();
    }

    private JPanel buildForm() {
        JPanel wrapper = new JPanel(new BorderLayout(6, 6));
        JPanel form = Ui.form();
        Ui.label(form, 0, 0, "Full name");
        Ui.cell(form, 1, 0, nameField);
        Ui.label(form, 2, 0, "Role");
        Ui.cell(form, 3, 0, roleField);
        Ui.label(form, 0, 1, "Specialization");
        Ui.cell(form, 1, 1, specField);
        Ui.label(form, 2, 1, "Certification");
        Ui.cell(form, 3, 1, certField);
        Ui.label(form, 0, 2, "Monthly salary");
        Ui.cell(form, 1, 2, salaryField);
        Ui.label(form, 2, 2, "Hire date");
        Ui.cell(form, 3, 2, hireField);
        Ui.label(form, 4, 2, "(yyyy-mm-dd)");

        JButton add = new JButton("New engineer");
        add.addActionListener(e -> clearForm());
        JButton save = new JButton("Save");
        save.addActionListener(e -> save());
        JButton delete = new JButton("Delete");
        delete.addActionListener(e -> delete());
        JButton refresh = new JButton("Refresh");
        refresh.addActionListener(e -> reload());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        buttons.add(add);
        buttons.add(save);
        buttons.add(delete);
        buttons.add(refresh);
        buttons.add(status);

        wrapper.add(form, BorderLayout.CENTER);
        wrapper.add(buttons, BorderLayout.SOUTH);
        return wrapper;
    }

    private void reload() {
        try {
            List<CyintellService.EngineerRow> engineers = CyintellService.engineerRows();
            List<Object[]> rows = new ArrayList<Object[]>();
            for (CyintellService.EngineerRow e : engineers) {
                rows.add(new Object[]{e.id, e.fullName, e.role, e.specialization,
                        e.certification, Ui.money(e.salary), e.hire, e.projects});
            }
            Ui.fill(model, rows);
            status.setText(engineers.size() + " engineer(s)");
        } catch (RuntimeException ex) {
            Ui.error(this, ex);
        }
    }

    private void select() {
        int row = table.getSelectedRow();
        if (row < 0) {
            return;
        }
        selectedId = (Long) model.getValueAt(row, 0);
        nameField.setText(text(row, 1));
        roleField.setText(text(row, 2));
        specField.setText(text(row, 3));
        certField.setText(text(row, 4));
        salaryField.setText(text(row, 5).replace(",", ""));
        hireField.setText(text(row, 6));
    }

    private String text(int row, int column) {
        Object value = model.getValueAt(row, column);
        return value == null ? "" : value.toString();
    }

    private void clearForm() {
        selectedId = null;
        nameField.setText("");
        roleField.setText("");
        specField.setText("");
        certField.setText("");
        salaryField.setText("");
        hireField.setText("");
        table.clearSelection();
        status.setText("new engineer");
    }

    private void save() {
        try {
            if (nameField.getText().trim().isEmpty()) {
                Ui.info(this, "An engineer needs a full name.");
                return;
            }
            double salary = salaryField.getText().trim().isEmpty()
                    ? 0 : Ui.parseMoney(salaryField.getText());
            CyintellService.saveEngineer(selectedId, nameField.getText().trim(),
                    roleField.getText().trim(), specField.getText().trim(),
                    certField.getText().trim(), salary, Ui.parseDate(hireField.getText()));
            status.setText("saved");
            clearForm();
            reload();
        } catch (RuntimeException ex) {
            Ui.error(this, ex);
        }
    }

    private void delete() {
        if (selectedId == null) {
            Ui.info(this, "Pick an engineer in the table first.");
            return;
        }
        if (!Ui.confirm(this, "Delete " + nameField.getText()
                + "?\n\nTheir project assignments are removed too.")) {
            return;
        }
        try {
            CyintellService.deleteEngineer(selectedId);
            clearForm();
            reload();
        } catch (RuntimeException ex) {
            Ui.error(this, ex);
        }
    }
}
