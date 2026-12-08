package eg.cyintell.is421.ui;

import eg.cyintell.is421.Seed;
import eg.cyintell.is421.service.CyintellService;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

/** Opening screen: totals straight from the aggregate JPQL queries. */
public class DashboardPanel extends JPanel {

    private final JPanel numbers = new JPanel(new GridBagLayout());

    public DashboardPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JLabel title = new JLabel("Cyintell IT Infrastructure & Security");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 20f));
        JLabel subtitle = new JLabel("Object-oriented database project (IS421) - ObjectDB + JPA");
        subtitle.setFont(subtitle.getFont().deriveFont(Font.PLAIN, 13f));

        JPanel header = new JPanel(new BorderLayout());
        header.add(title, BorderLayout.NORTH);
        header.add(subtitle, BorderLayout.CENTER);

        JScrollPane scroll = new JScrollPane(numbers);
        scroll.setBorder(BorderFactory.createTitledBorder("Live totals (aggregate JPQL)"));

        JTextArea about = new JTextArea(
                "Six entity types: Client, Engineer, ServiceItem, Project, Invoice, Payment.\n"
              + "Client 1-N Project, Project N-M Engineer, Project N-M ServiceItem,\n"
              + "Project 1-N Invoice, Invoice 1-N Payment.\n\n"
              + "Every screen reads and writes the ObjectDB file through an EntityManager\n"
              + "inside an explicit transaction.");
        about.setEditable(false);
        about.setOpaque(false);
        about.setFont(about.getFont().deriveFont(13f));

        JButton refresh = new JButton("Refresh");
        refresh.addActionListener(e -> reload());
        JButton seed = new JButton("Load sample data");
        seed.addActionListener(e -> loadSampleData());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        buttons.add(refresh);
        buttons.add(seed);

        JPanel south = new JPanel(new BorderLayout());
        south.add(about, BorderLayout.CENTER);
        south.add(buttons, BorderLayout.SOUTH);

        add(header, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
        add(south, BorderLayout.SOUTH);

        reload();
    }

    private void reload() {
        try {
            Map<String, String> values = CyintellService.dashboard();
            numbers.removeAll();
            int y = 0;
            for (Map.Entry<String, String> entry : values.entrySet()) {
                GridBagConstraints gc = new GridBagConstraints();
                gc.gridx = 0;
                gc.gridy = y;
                gc.anchor = GridBagConstraints.WEST;
                gc.insets = new Insets(4, 10, 4, 40);
                JLabel name = new JLabel(entry.getKey());
                name.setFont(name.getFont().deriveFont(13f));
                numbers.add(name, gc);

                gc.gridx = 1;
                gc.weightx = 1;
                gc.insets = new Insets(4, 0, 4, 10);
                JLabel value = new JLabel(entry.getValue());
                value.setFont(value.getFont().deriveFont(Font.BOLD, 13f));
                numbers.add(value, gc);
                y++;
            }
            GridBagConstraints filler = new GridBagConstraints();
            filler.gridx = 0;
            filler.gridy = y;
            filler.gridwidth = 2;
            filler.weighty = 1;
            filler.fill = GridBagConstraints.BOTH;
            numbers.add(new JLabel(""), filler);
            numbers.revalidate();
            numbers.repaint();
        } catch (RuntimeException ex) {
            Ui.error(this, ex);
        }
    }

    private void loadSampleData() {
        try {
            if (!"0".equals(CyintellService.dashboard().get("Clients"))) {
                Ui.info(this, "The database already has data. Delete db/cyintell.odb "
                        + "or run run-demo.sh to start from an empty file.");
                return;
            }
            Seed.run();
            reload();
            Ui.info(this, "Sample data loaded.");
        } catch (RuntimeException ex) {
            Ui.error(this, ex);
        }
    }
}
