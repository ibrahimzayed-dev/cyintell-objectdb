package eg.cyintell.is421.ui;

import eg.cyintell.is421.entity.InvoiceStatus;
import eg.cyintell.is421.entity.PaymentMethod;
import eg.cyintell.is421.service.CyintellService;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

/** Invoices and the payments received against them. */
public class InvoicesPanel extends JPanel {

    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"ID", "Invoice", "Project", "Amount", "Paid", "Status", "Issued", "Due"},
            0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JTable table = new JTable(model);
    private final JTextField numberField = Ui.field(16);
    private final JComboBox<CyintellService.ProjectRow> projectBox =
            new JComboBox<CyintellService.ProjectRow>();
    private final JTextField amountField = Ui.field(14);
    private final JTextField issueField = Ui.field(12);
    private final JTextField dueField = Ui.field(12);
    private final JComboBox<InvoiceStatus> statusBox =
            new JComboBox<InvoiceStatus>(InvoiceStatus.values());
    private final JLabel status = new JLabel(" ");

    private final DefaultTableModel paymentModel = new DefaultTableModel(
            new Object[]{"ID", "Paid on", "Amount", "Method", "Reference"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable paymentTable = new JTable(paymentModel);
    private final JTextField paymentAmount = Ui.field(12);
    private final JTextField paymentDate = Ui.field(12);
    private final JComboBox<PaymentMethod> paymentMethod =
            new JComboBox<PaymentMethod>(PaymentMethod.values());
    private final JTextField paymentReference = Ui.field(16);

    private Long selectedId;

    public InvoicesPanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        table.setRowHeight(22);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                select();
            }
        });

        Ui.widths(table, 50, 130, 110, 120, 120, 130, 90, 90);
        Ui.widths(paymentTable, 50, 90, 110, 130, 200);
        JScrollPane invoiceScroll = new JScrollPane(table);
        invoiceScroll.setBorder(BorderFactory.createTitledBorder("Invoices"));

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, invoiceScroll,
                buildPayments());
        split.setResizeWeight(0.6);

        add(buildForm(), BorderLayout.NORTH);
        add(split, BorderLayout.CENTER);
        add(buildButtons(), BorderLayout.SOUTH);

        reload();
    }

    private JPanel buildForm() {
        JPanel form = Ui.form();
        Ui.label(form, 0, 0, "Invoice number");
        Ui.cell(form, 1, 0, numberField);
        Ui.label(form, 2, 0, "Project");
        Ui.cell(form, 3, 0, projectBox);
        Ui.label(form, 0, 1, "Amount");
        Ui.cell(form, 1, 1, amountField);
        Ui.label(form, 2, 1, "Status");
        Ui.cell(form, 3, 1, statusBox);
        Ui.label(form, 0, 2, "Issued");
        Ui.cell(form, 1, 2, issueField);
        Ui.label(form, 2, 2, "Due");
        Ui.cell(form, 3, 2, dueField);
        Ui.label(form, 4, 2, "(yyyy-mm-dd)");
        return form;
    }

    private JPanel buildPayments() {
        JPanel panel = new JPanel(new BorderLayout(6, 6));
        paymentTable.setRowHeight(22);
        paymentTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scroll = new JScrollPane(paymentTable);
        scroll.setBorder(BorderFactory.createTitledBorder("Payments of the selected invoice"));
        panel.add(scroll, BorderLayout.CENTER);

        JPanel form = Ui.form();
        Ui.label(form, 0, 0, "Amount");
        Ui.cell(form, 1, 0, paymentAmount);
        Ui.label(form, 2, 0, "Paid on");
        Ui.cell(form, 3, 0, paymentDate);
        Ui.label(form, 4, 0, "Method");
        Ui.cell(form, 5, 0, paymentMethod);
        Ui.label(form, 6, 0, "Reference");
        Ui.cell(form, 7, 0, paymentReference);

        JButton add = new JButton("Add payment");
        add.addActionListener(e -> addPayment());
        JButton remove = new JButton("Delete payment");
        remove.addActionListener(e -> deletePayment());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        buttons.add(add);
        buttons.add(remove);

        JPanel south = new JPanel(new BorderLayout());
        south.add(form, BorderLayout.CENTER);
        south.add(buttons, BorderLayout.SOUTH);
        panel.add(south, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildButtons() {
        JButton add = new JButton("New invoice");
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
        return buttons;
    }

    private void reload() {
        try {
            List<CyintellService.InvoiceRow> invoices = CyintellService.invoices();
            List<Object[]> rows = new ArrayList<Object[]>();
            for (CyintellService.InvoiceRow i : invoices) {
                rows.add(new Object[]{i.id, i.number, i.project, Ui.money(i.amount),
                        Ui.money(i.paid), i.status, i.issue, i.due});
            }
            Ui.fill(model, rows);

            projectBox.setModel(new DefaultComboBoxModel<CyintellService.ProjectRow>(
                    CyintellService.projects().toArray(new CyintellService.ProjectRow[0])));
            status.setText(invoices.size() + " invoice(s)");
        } catch (RuntimeException ex) {
            Ui.error(this, ex);
        }
    }

    private void select() {
        int row = table.getSelectedRow();
        if (row < 0) {
            return;
        }
        try {
            selectedId = (Long) model.getValueAt(row, 0);
            numberField.setText(text(row, 1));
            amountField.setText(text(row, 3).replace(",", ""));
            statusBox.setSelectedItem(InvoiceStatus.valueOf(text(row, 5)));
            issueField.setText(text(row, 6));
            dueField.setText(text(row, 7));

            String projectCode = text(row, 2);
            for (int i = 0; i < projectBox.getItemCount(); i++) {
                if (projectBox.getItemAt(i).code.equals(projectCode)) {
                    projectBox.setSelectedIndex(i);
                    break;
                }
            }
            reloadPayments();
        } catch (RuntimeException ex) {
            Ui.error(this, ex);
        }
    }

    private void reloadPayments() {
        List<Object[]> rows = new ArrayList<Object[]>();
        if (selectedId != null) {
            for (CyintellService.PaymentRow p : CyintellService.paymentsOf(selectedId)) {
                rows.add(new Object[]{p.id, p.paidOn, Ui.money(p.amount), p.method, p.reference});
            }
        }
        Ui.fill(paymentModel, rows);
    }

    private String text(int row, int column) {
        Object value = model.getValueAt(row, column);
        return value == null ? "" : value.toString();
    }

    private void clearForm() {
        selectedId = null;
        numberField.setText("");
        amountField.setText("");
        issueField.setText("");
        dueField.setText("");
        statusBox.setSelectedItem(InvoiceStatus.DRAFT);
        table.clearSelection();
        Ui.fill(paymentModel, new ArrayList<Object[]>());
        status.setText("new invoice");
    }

    private void save() {
        try {
            if (numberField.getText().trim().isEmpty()) {
                Ui.info(this, "An invoice needs a number.");
                return;
            }
            CyintellService.ProjectRow project =
                    (CyintellService.ProjectRow) projectBox.getSelectedItem();
            double amount = amountField.getText().trim().isEmpty()
                    ? 0 : Ui.parseMoney(amountField.getText());
            CyintellService.saveInvoice(selectedId, numberField.getText().trim(), amount,
                    Ui.parseDate(issueField.getText()), Ui.parseDate(dueField.getText()),
                    (InvoiceStatus) statusBox.getSelectedItem(),
                    project == null ? null : project.id);
            status.setText("saved");
            clearForm();
            reload();
        } catch (RuntimeException ex) {
            Ui.error(this, ex);
        }
    }

    private void delete() {
        if (selectedId == null) {
            Ui.info(this, "Pick an invoice in the table first.");
            return;
        }
        if (!Ui.confirm(this, "Delete invoice " + numberField.getText()
                + " and its payments?")) {
            return;
        }
        try {
            CyintellService.deleteInvoice(selectedId);
            clearForm();
            reload();
        } catch (RuntimeException ex) {
            Ui.error(this, ex);
        }
    }

    private void addPayment() {
        if (selectedId == null) {
            Ui.info(this, "Pick an invoice first.");
            return;
        }
        try {
            double amount = Ui.parseMoney(paymentAmount.getText());
            CyintellService.addPayment(selectedId, amount, Ui.parseDate(paymentDate.getText()),
                    (PaymentMethod) paymentMethod.getSelectedItem(),
                    paymentReference.getText().trim());
            paymentAmount.setText("");
            paymentReference.setText("");
            reload();
            reloadPayments();
            status.setText("payment recorded");
        } catch (RuntimeException ex) {
            Ui.error(this, ex);
        }
    }

    private void deletePayment() {
        int row = paymentTable.getSelectedRow();
        if (row < 0) {
            Ui.info(this, "Pick a payment in the lower table first.");
            return;
        }
        try {
            Long id = (Long) paymentModel.getValueAt(row, 0);
            CyintellService.deletePayment(id);
            reloadPayments();
            reload();
        } catch (RuntimeException ex) {
            Ui.error(this, ex);
        }
    }
}
