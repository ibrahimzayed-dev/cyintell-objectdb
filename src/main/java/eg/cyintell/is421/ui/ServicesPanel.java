package eg.cyintell.is421.ui;

import eg.cyintell.is421.entity.ServiceCategory;
import eg.cyintell.is421.service.CyintellService;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

/** The systems Cyintell installs: price list plus add / edit / delete form. */
public class ServicesPanel extends JPanel {

    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"ID", "Name", "Category", "Unit price", "Vendor", "Description",
                         "Used on projects"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JTable table = new JTable(model);
    private final JTextField nameField = Ui.field(24);
    private final JComboBox<ServiceCategory> categoryBox =
            new JComboBox<ServiceCategory>(ServiceCategory.values());
    private final JTextField priceField = Ui.field(14);
    private final JTextField vendorField = Ui.field(20);
    private final JTextField descriptionField = Ui.field(34);
    private final JLabel status = new JLabel(" ");

    private Long selectedId;

    public ServicesPanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        table.setRowHeight(22);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                select();
            }
        });
        Ui.widths(table, 50, 260, 170, 110, 110, 330, 110);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createTitledBorder("Service catalogue"));
        add(scroll, BorderLayout.CENTER);
        add(buildForm(), BorderLayout.SOUTH);

        reload();
    }

    private JPanel buildForm() {
        JPanel wrapper = new JPanel(new BorderLayout(6, 6));
        JPanel form = Ui.form();
        Ui.label(form, 0, 0, "Name");
        Ui.cell(form, 1, 0, nameField);
        Ui.label(form, 2, 0, "Category");
        Ui.cell(form, 3, 0, categoryBox);
        Ui.label(form, 0, 1, "Unit price");
        Ui.cell(form, 1, 1, priceField);
        Ui.label(form, 2, 1, "Vendor");
        Ui.cell(form, 3, 1, vendorField);
        Ui.label(form, 0, 2, "Description");
        Ui.cell(form, 1, 2, descriptionField);

        JButton add = new JButton("New service");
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
            List<CyintellService.ServiceRow> services = CyintellService.serviceRows();
            List<Object[]> rows = new ArrayList<Object[]>();
            for (CyintellService.ServiceRow s : services) {
                rows.add(new Object[]{s.id, s.name, s.category, Ui.money(s.unitPrice),
                        s.vendor, s.description, s.projects});
            }
            Ui.fill(model, rows);
            status.setText(services.size() + " service(s)");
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
        categoryBox.setSelectedItem(ServiceCategory.valueOf(text(row, 2)));
        priceField.setText(text(row, 3).replace(",", ""));
        vendorField.setText(text(row, 4));
        descriptionField.setText(text(row, 5));
    }

    private String text(int row, int column) {
        Object value = model.getValueAt(row, column);
        return value == null ? "" : value.toString();
    }

    private void clearForm() {
        selectedId = null;
        nameField.setText("");
        categoryBox.setSelectedIndex(0);
        priceField.setText("");
        vendorField.setText("");
        descriptionField.setText("");
        table.clearSelection();
        status.setText("new service");
    }

    private void save() {
        try {
            if (nameField.getText().trim().isEmpty()) {
                Ui.info(this, "A service needs a name.");
                return;
            }
            double price = priceField.getText().trim().isEmpty()
                    ? 0 : Ui.parseMoney(priceField.getText());
            CyintellService.saveService(selectedId, nameField.getText().trim(),
                    (ServiceCategory) categoryBox.getSelectedItem(), price,
                    vendorField.getText().trim(), descriptionField.getText().trim());
            status.setText("saved");
            clearForm();
            reload();
        } catch (RuntimeException ex) {
            Ui.error(this, ex);
        }
    }

    private void delete() {
        if (selectedId == null) {
            Ui.info(this, "Pick a service in the table first.");
            return;
        }
        if (!Ui.confirm(this, "Delete " + nameField.getText()
                + "?\n\nIt is removed from the projects that use it.")) {
            return;
        }
        try {
            CyintellService.deleteService(selectedId);
            clearForm();
            reload();
        } catch (RuntimeException ex) {
            Ui.error(this, ex);
        }
    }
}
