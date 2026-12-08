package eg.cyintell.is421.ui;

import eg.cyintell.is421.entity.Client;
import eg.cyintell.is421.entity.Engineer;
import eg.cyintell.is421.entity.ProjectStatus;
import eg.cyintell.is421.entity.ServiceItem;
import eg.cyintell.is421.service.CyintellService;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

/**
 * Projects screen: the interesting one, because a project is where the
 * one-to-many and many-to-many relations meet.
 */
public class ProjectsPanel extends JPanel {

    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"ID", "Code", "Title", "Client", "Status", "Budget", "Engineers",
                         "Services", "Invoices", "Start"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JTable table = new JTable(model);
    private final JTextField codeField = Ui.field(12);
    private final JTextField titleField = Ui.field(30);
    private final JTextField budgetField = Ui.field(14);
    private final JComboBox<ProjectStatus> statusBox =
            new JComboBox<ProjectStatus>(ProjectStatus.values());
    private final JTextField startField = Ui.field(12);
    private final JTextField endField = Ui.field(12);
    private final JComboBox<Client> clientBox = new JComboBox<Client>();
    private final DefaultListModel<Engineer> engineerModel = new DefaultListModel<Engineer>();
    private final JList<Engineer> engineerList = new JList<Engineer>(engineerModel);
    private final DefaultListModel<ServiceItem> serviceModel = new DefaultListModel<ServiceItem>();
    private final JList<ServiceItem> serviceList = new JList<ServiceItem>(serviceModel);
    private final JLabel status = new JLabel(" ");

    private Long selectedId;

    public ProjectsPanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        table.setRowHeight(22);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                select();
            }
        });
        Ui.widths(table, 50, 110, 260, 150, 100, 110, 80, 80, 80, 90);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createTitledBorder("Projects"));
        add(scroll, BorderLayout.CENTER);
        add(buildForm(), BorderLayout.SOUTH);

        reload();
    }

    private JPanel buildForm() {
        JPanel wrapper = new JPanel(new BorderLayout(6, 6));
        JPanel form = Ui.form();

        Ui.label(form, 0, 0, "Code");
        Ui.cell(form, 1, 0, codeField);
        Ui.label(form, 2, 0, "Title");
        Ui.cell(form, 3, 0, titleField);
        Ui.label(form, 0, 1, "Client");
        Ui.cell(form, 1, 1, clientBox);
        Ui.label(form, 2, 1, "Status");
        Ui.cell(form, 3, 1, statusBox);
        Ui.label(form, 0, 2, "Budget");
        Ui.cell(form, 1, 2, budgetField);
        Ui.label(form, 2, 2, "Start (yyyy-mm-dd)");
        Ui.cell(form, 3, 2, startField);
        Ui.label(form, 0, 3, "End (yyyy-mm-dd)");
        Ui.cell(form, 1, 3, endField);

        engineerList.setVisibleRowCount(5);
        serviceList.setVisibleRowCount(5);
        JScrollPane engineerScroll = new JScrollPane(engineerList);
        engineerScroll.setBorder(BorderFactory.createTitledBorder("Engineers on the project (multi-select)"));
        JScrollPane serviceScroll = new JScrollPane(serviceList);
        serviceScroll.setBorder(BorderFactory.createTitledBorder("Systems installed (multi-select)"));
        JPanel relations = new JPanel(new java.awt.GridLayout(1, 2, 10, 0));
        relations.add(engineerScroll);
        relations.add(serviceScroll);
        relations.setPreferredSize(new Dimension(1000, 130));

        JButton add = new JButton("New project");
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

        wrapper.add(form, BorderLayout.NORTH);
        wrapper.add(relations, BorderLayout.CENTER);
        wrapper.add(buttons, BorderLayout.SOUTH);
        return wrapper;
    }

    private void reload() {
        try {
            List<CyintellService.ProjectRow> projects = CyintellService.projects();
            List<Object[]> rows = new ArrayList<Object[]>();
            for (CyintellService.ProjectRow p : projects) {
                rows.add(new Object[]{p.id, p.code, p.title, p.client, p.status,
                        Ui.money(p.budget), p.engineers, p.services, p.invoices, p.start});
            }
            Ui.fill(model, rows);

            clientBox.setModel(new DefaultComboBoxModel<Client>(
                    CyintellService.clients().toArray(new Client[0])));
            engineerModel.clear();
            for (Engineer e : CyintellService.engineers()) {
                engineerModel.addElement(e);
            }
            serviceModel.clear();
            for (ServiceItem s : CyintellService.services()) {
                serviceModel.addElement(s);
            }
            status.setText(projects.size() + " project(s)");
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
            codeField.setText(text(row, 1));
            titleField.setText(text(row, 2));
            statusBox.setSelectedItem(ProjectStatus.valueOf(text(row, 4)));
            budgetField.setText(text(row, 5).replace(",", ""));
            startField.setText(text(row, 9));
            endField.setText("");

            String clientName = text(row, 3);
            for (int i = 0; i < clientBox.getItemCount(); i++) {
                if (clientBox.getItemAt(i).getName().equals(clientName)) {
                    clientBox.setSelectedIndex(i);
                    break;
                }
            }

            List<Long> engineerIds = CyintellService.engineerIdsOf(selectedId);
            List<Integer> engineerIndexes = new ArrayList<Integer>();
            for (int i = 0; i < engineerModel.size(); i++) {
                if (engineerIds.contains(engineerModel.get(i).getId())) {
                    engineerIndexes.add(i);
                }
            }
            engineerList.setSelectedIndices(toIntArray(engineerIndexes));

            List<Long> serviceIds = CyintellService.serviceIdsOf(selectedId);
            List<Integer> serviceIndexes = new ArrayList<Integer>();
            for (int i = 0; i < serviceModel.size(); i++) {
                if (serviceIds.contains(serviceModel.get(i).getId())) {
                    serviceIndexes.add(i);
                }
            }
            serviceList.setSelectedIndices(toIntArray(serviceIndexes));
        } catch (RuntimeException ex) {
            Ui.error(this, ex);
        }
    }

    private int[] toIntArray(List<Integer> values) {
        int[] out = new int[values.size()];
        for (int i = 0; i < values.size(); i++) {
            out[i] = values.get(i);
        }
        return out;
    }

    private String text(int row, int column) {
        Object value = model.getValueAt(row, column);
        return value == null ? "" : value.toString();
    }

    private void clearForm() {
        selectedId = null;
        codeField.setText("");
        titleField.setText("");
        budgetField.setText("");
        statusBox.setSelectedItem(ProjectStatus.PLANNED);
        startField.setText("");
        endField.setText("");
        engineerList.clearSelection();
        serviceList.clearSelection();
        table.clearSelection();
        status.setText("new project");
    }

    private void save() {
        try {
            if (codeField.getText().trim().isEmpty()) {
                Ui.info(this, "A project needs a code.");
                return;
            }
            Client client = (Client) clientBox.getSelectedItem();
            List<Long> engineerIds = new ArrayList<Long>();
            for (Engineer e : engineerList.getSelectedValuesList()) {
                engineerIds.add(e.getId());
            }
            List<Long> serviceIds = new ArrayList<Long>();
            for (ServiceItem s : serviceList.getSelectedValuesList()) {
                serviceIds.add(s.getId());
            }
            double budget = budgetField.getText().trim().isEmpty()
                    ? 0 : Ui.parseMoney(budgetField.getText());
            CyintellService.saveProject(selectedId, codeField.getText().trim(),
                    titleField.getText().trim(), budget,
                    (ProjectStatus) statusBox.getSelectedItem(),
                    Ui.parseDate(startField.getText()), Ui.parseDate(endField.getText()),
                    client == null ? null : client.getId(), engineerIds, serviceIds);
            status.setText("saved");
            clearForm();
            reload();
        } catch (RuntimeException ex) {
            Ui.error(this, ex);
        }
    }

    private void delete() {
        if (selectedId == null) {
            Ui.info(this, "Pick a project in the table first.");
            return;
        }
        try {
            long invoices = CyintellService.invoicesOfProject(selectedId);
            String warning = "Delete project " + codeField.getText() + "?"
                    + (invoices > 0 ? "\n\nThis also deletes " + invoices
                       + " invoice(s) and their payments." : "");
            if (!Ui.confirm(this, warning)) {
                return;
            }
            CyintellService.deleteProject(selectedId);
            clearForm();
            reload();
        } catch (RuntimeException ex) {
            Ui.error(this, ex);
        }
    }
}
