package eg.cyintell.is421.ui;

import eg.cyintell.is421.db.Db;
import eg.cyintell.is421.entity.Engineer;
import eg.cyintell.is421.entity.Invoice;
import eg.cyintell.is421.entity.InvoiceStatus;
import eg.cyintell.is421.entity.Project;
import eg.cyintell.is421.entity.ProjectStatus;
import eg.cyintell.is421.entity.ServiceItem;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import javax.persistence.EntityManager;
import javax.persistence.Query;
import javax.persistence.TypedQuery;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

/** Runs the JPQL queries the brief asks for and shows the rows they return. */
public class QueriesPanel extends JPanel {

    private static final class QueryDef {
        final String title;
        final Function<EntityManager, List<String>> body;

        QueryDef(String title, Function<EntityManager, List<String>> body) {
            this.title = title;
            this.body = body;
        }

        @Override
        public String toString() {
            return title;
        }
    }

    private final List<QueryDef> definitions = new ArrayList<QueryDef>();
    private final JComboBox<QueryDef> picker = new JComboBox<QueryDef>();
    private final JTextArea output = new JTextArea();
    private final JLabel status = new JLabel(" ");

    public QueriesPanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        registerQueries();

        output.setEditable(false);
        output.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));

        for (QueryDef def : definitions) {
            picker.addItem(def);
        }

        JButton run = new JButton("Run query");
        run.addActionListener(e -> run());
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        top.add(new JLabel("Query:"));
        top.add(picker);
        top.add(run);
        top.add(status);

        JScrollPane scroll = new JScrollPane(output);
        scroll.setBorder(BorderFactory.createTitledBorder("Result"));

        add(top, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);

        run();
    }

    private void run() {
        QueryDef def = (QueryDef) picker.getSelectedItem();
        if (def == null) {
            return;
        }
        try {
            List<String> lines = Db.read(def.body);
            StringBuilder sb = new StringBuilder();
            sb.append(def.title).append('\n');
            sb.append("--------------------------------------------------------------\n");
            if (lines.isEmpty()) {
                sb.append("(no rows)\n");
            }
            for (String line : lines) {
                sb.append(line).append('\n');
            }
            sb.append('\n').append(lines.size()).append(" row(s)\n");
            output.setText(sb.toString());
            output.setCaretPosition(0);
            status.setText(lines.size() + " row(s)");
        } catch (RuntimeException ex) {
            output.setText("Query failed: " + ex.getMessage() + "\n");
            Ui.error(this, ex);
        }
    }

    private static String pad(String text, int width) {
        String value = text == null ? "" : text;
        if (value.length() >= width) {
            return value.substring(0, width);
        }
        StringBuilder sb = new StringBuilder(value);
        while (sb.length() < width) {
            sb.append(' ');
        }
        return sb.toString();
    }

    private void registerQueries() {
        definitions.add(new QueryDef("1. Plain Query - services above 200,000 EGP", em -> {
            Query q = em.createQuery("SELECT s FROM ServiceItem s WHERE s.unitPrice > :min "
                    + "ORDER BY s.unitPrice DESC");
            q.setParameter("min", 200000.0);
            List<?> rows = q.getResultList();
            List<String> out = new ArrayList<String>();
            for (Object row : rows) {
                ServiceItem s = (ServiceItem) row;
                out.add(pad(s.getName(), 42) + pad(String.valueOf(s.getCategory()), 20)
                        + Ui.money(s.getUnitPrice()));
            }
            return out;
        }));

        definitions.add(new QueryDef("2. TypedQuery - projects above 600,000 EGP", em -> {
            TypedQuery<Project> q = em.createQuery(
                    "SELECT p FROM Project p WHERE p.budget > :min ORDER BY p.budget DESC",
                    Project.class);
            q.setParameter("min", 600000.0);
            List<String> out = new ArrayList<String>();
            for (Project p : q.getResultList()) {
                out.add(pad(p.getCode(), 14) + pad(p.getTitle(), 40)
                        + pad(Ui.money(p.getBudget()), 16) + p.getStatus());
            }
            return out;
        }));

        definitions.add(new QueryDef("3. Ordinal parameter - engineers by specialization", em -> {
            TypedQuery<Engineer> q = em.createQuery(
                    "SELECT e FROM Engineer e WHERE e.specialization = ?1 ORDER BY e.fullName",
                    Engineer.class);
            q.setParameter(1, "Networking");
            List<String> out = new ArrayList<String>();
            for (Engineer e : q.getResultList()) {
                out.add(pad(e.getFullName(), 22) + pad(e.getRole(), 30) + e.getCertification());
            }
            return out;
        }));

        definitions.add(new QueryDef("4. Named query - projects by status", em -> {
            TypedQuery<Project> q = em.createNamedQuery("Project.findByStatus", Project.class);
            q.setParameter("status", ProjectStatus.ACTIVE);
            List<String> out = new ArrayList<String>();
            for (Project p : q.getResultList()) {
                out.add(pad(p.getCode(), 14) + pad(p.getTitle(), 40)
                        + pad(Ui.money(p.getBudget()), 16) + p.getClient().getName());
            }
            return out;
        }));

        definitions.add(new QueryDef("5. Named query - unpaid invoices", em -> {
            TypedQuery<Invoice> q = em.createNamedQuery("Invoice.findUnpaid", Invoice.class);
            q.setParameter("paidStatus", InvoiceStatus.PAID);
            List<String> out = new ArrayList<String>();
            for (Invoice i : q.getResultList()) {
                out.add(pad(i.getInvoiceNumber(), 16) + pad(Ui.money(i.getAmount()), 16)
                        + pad(String.valueOf(i.getStatus()), 16)
                        + pad(i.getProject().getCode(), 14) + "due " + i.getDueDate());
            }
            return out;
        }));

        definitions.add(new QueryDef("6. Aggregate - project budgets COUNT/SUM/AVG/MIN/MAX", em -> {
            Object[] row = (Object[]) em.createNamedQuery("Project.budgetSummary").getSingleResult();
            List<String> out = new ArrayList<String>();
            out.add("COUNT = " + row[0]);
            if (row[1] != null) {
                out.add("SUM   = " + Ui.moneyFull((Double) row[1]));
                out.add("AVG   = " + Ui.moneyFull((Double) row[2]));
                out.add("MIN   = " + Ui.moneyFull((Double) row[3]));
                out.add("MAX   = " + Ui.moneyFull((Double) row[4]));
            }
            return out;
        }));

        definitions.add(new QueryDef("7. Aggregate - invoices COUNT/SUM/AVG/MIN/MAX", em -> {
            Object[] row = (Object[]) em.createNamedQuery("Invoice.amountSummary")
                    .getSingleResult();
            List<String> out = new ArrayList<String>();
            out.add("COUNT = " + row[0]);
            if (row[1] != null) {
                out.add("SUM   = " + Ui.moneyFull((Double) row[1]));
                out.add("AVG   = " + Ui.moneyFull((Double) row[2]));
                out.add("MIN   = " + Ui.moneyFull((Double) row[3]));
                out.add("MAX   = " + Ui.moneyFull((Double) row[4]));
            }
            return out;
        }));

        definitions.add(new QueryDef("8. GROUP BY - budget per project status", em -> {
            List<Object[]> rows = em.createNamedQuery("Project.budgetByStatus").getResultList();
            List<String> out = new ArrayList<String>();
            for (Object[] r : rows) {
                out.add(pad(String.valueOf(r[0]), 14) + "count=" + pad(String.valueOf(r[1]), 5)
                        + "total=" + pad(Ui.money((Double) r[2]), 16)
                        + "avg=" + Ui.money((Double) r[3]));
            }
            return out;
        }));

        definitions.add(new QueryDef("9. JOIN + GROUP BY - invoiced total per client", em -> {
            List<Object[]> rows = em.createNamedQuery("Invoice.totalPerClient").getResultList();
            List<String> out = new ArrayList<String>();
            for (Object[] r : rows) {
                out.add(pad(String.valueOf(r[0]), 32) + "invoices=" + pad(String.valueOf(r[1]), 5)
                        + "total=" + Ui.money((Double) r[2]));
            }
            return out;
        }));

        definitions.add(new QueryDef("10. GROUP BY - engineer workload", em -> {
            List<Object[]> rows = em.createNamedQuery("Project.engineerWorkload").getResultList();
            List<String> out = new ArrayList<String>();
            for (Object[] r : rows) {
                out.add(pad(String.valueOf(r[0]), 24) + "projects=" + r[1]);
            }
            return out;
        }));

        definitions.add(new QueryDef("11. GROUP BY - payments per method", em -> {
            List<Object[]> rows = em.createNamedQuery("Payment.totalPerMethod").getResultList();
            List<String> out = new ArrayList<String>();
            for (Object[] r : rows) {
                out.add(pad(String.valueOf(r[0]), 16) + "count=" + pad(String.valueOf(r[1]), 5)
                        + "total=" + Ui.money((Double) r[2]));
            }
            return out;
        }));

        definitions.add(new QueryDef("12. Named query - engineers with no project", em -> {
            List<Engineer> rows = em.createNamedQuery("Engineer.findWithoutProjects", Engineer.class)
                    .getResultList();
            List<String> out = new ArrayList<String>();
            for (Engineer e : rows) {
                out.add(pad(e.getFullName(), 22) + pad(e.getRole(), 30) + e.getSpecialization());
            }
            return out;
        }));

        definitions.add(new QueryDef("13. Named query - clients by industry", em -> {
            List<eg.cyintell.is421.entity.Client> rows = em
                    .createNamedQuery("Client.findByIndustry", eg.cyintell.is421.entity.Client.class)
                    .setParameter("industry", "Manufacturing")
                    .getResultList();
            List<String> out = new ArrayList<String>();
            for (eg.cyintell.is421.entity.Client c : rows) {
                out.add(pad(c.getName(), 32) + pad(c.getIndustry(), 18) + c.getCity());
            }
            return out;
        }));
    }
}
