package eg.cyintell.is421.ui;

import eg.cyintell.is421.entity.Client;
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

/** Client list plus an add / edit / delete form. */
public class ClientsPanel extends JPanel {

    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"ID", "Name", "Industry", "Contact person", "Email", "Phone", "City",
                         "Client since"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JTable table = new JTable(model);
    private final JTextField nameField = Ui.field(22);
    private final JTextField industryField = Ui.field(22);
    private final JTextField contactField = Ui.field(22);
    private final JTextField emailField = Ui.field(22);
    private final JTextField phoneField = Ui.field(16);
    private final JTextField cityField = Ui.field(16);
    private final JTextField sinceField = Ui.field(10);
    private final JLabel status = new JLabel(" ");

    private Long selectedId;

    public ClientsPanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        table.setRowHeight(22);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                select();
            }
        });
        Ui.widths(table, 50, 190, 130, 170, 210, 120, 110, 90);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createTitledBorder("Clients"));
        add(scroll, BorderLayout.CENTER);
        add(buildForm(), BorderLayout.SOUTH);

        reload();
    }

    private JPanel buildForm() {
        JPanel wrapper = new JPanel(new BorderLayout(6, 6));
        JPanel form = Ui.form();
        Ui.label(form, 0, 0, "Name");
        Ui.cell(form, 1, 0, nameField);
        Ui.label(form, 2, 0, "Industry");
        Ui.cell(form, 3, 0, industryField);
        Ui.label(form, 0, 1, "Contact person");
        Ui.cell(form, 1, 1, contactField);
        Ui.label(form, 2, 1, "Email");
        Ui.cell(form, 3, 1, emailField);
        Ui.label(form, 0, 2, "Phone");
        Ui.cell(form, 1, 2, phoneField);
        Ui.label(form, 2, 2, "City");
        Ui.cell(form, 3, 2, cityField);
        Ui.label(form, 0, 3, "Client since");
        Ui.cell(form, 1, 3, sinceField);
        Ui.label(form, 2, 3, "(yyyy-mm-dd)");

        JButton add = new JButton("New client");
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
            List<Client> clients = CyintellService.clients();
            List<Object[]> rows = new ArrayList<Object[]>();
            for (Client c : clients) {
                rows.add(new Object[]{c.getId(), c.getName(), c.getIndustry(), c.getContactPerson(),
                        c.getEmail(), c.getPhone(), c.getCity(), Ui.dateText(c.getClientSince())});
            }
            Ui.fill(model, rows);
            status.setText(clients.size() + " client(s)");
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
        industryField.setText(text(row, 2));
        contactField.setText(text(row, 3));
        emailField.setText(text(row, 4));
        phoneField.setText(text(row, 5));
        cityField.setText(text(row, 6));
        sinceField.setText(text(row, 7));
    }

    private String text(int row, int column) {
        Object value = model.getValueAt(row, column);
        return value == null ? "" : value.toString();
    }

    private void clearForm() {
        selectedId = null;
        nameField.setText("");
        industryField.setText("");
        contactField.setText("");
        emailField.setText("");
        phoneField.setText("");
        cityField.setText("");
        sinceField.setText("");
        table.clearSelection();
        status.setText("new client");
    }

    private void save() {
        try {
            if (nameField.getText().trim().isEmpty()) {
                Ui.info(this, "A client needs a name.");
                return;
            }
            CyintellService.saveClient(selectedId, nameField.getText().trim(),
                    industryField.getText().trim(), contactField.getText().trim(),
                    emailField.getText().trim(), phoneField.getText().trim(),
                    cityField.getText().trim(), Ui.parseDate(sinceField.getText()));
            status.setText("saved");
            clearForm();
            reload();
        } catch (RuntimeException ex) {
            Ui.error(this, ex);
        }
    }

    private void delete() {
        if (selectedId == null) {
            Ui.info(this, "Pick a client in the table first.");
            return;
        }
        try {
            long projects = CyintellService.projectsOfClient(selectedId);
            String warning = "Delete " + nameField.getText() + "?"
                    + (projects > 0 ? "\n\nThis also deletes " + projects
                       + " project(s) with their invoices and payments." : "");
            if (!Ui.confirm(this, warning)) {
                return;
            }
            CyintellService.deleteClient(selectedId);
            clearForm();
            reload();
        } catch (RuntimeException ex) {
            Ui.error(this, ex);
        }
    }
}
