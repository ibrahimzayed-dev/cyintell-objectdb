package eg.cyintell.is421.ui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.io.File;
import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JTabbedPane;
import javax.swing.SwingUtilities;

/** The main window: one tab per entity type, plus the dashboard and the query runner. */
public class MainFrame extends JFrame {

    public MainFrame() {
        this(0);
    }

    public MainFrame(int initialTab) {
        super("Cyintell - Object Oriented Database project (IS421)");

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Dashboard", new DashboardPanel());
        tabs.addTab("Clients", new ClientsPanel());
        tabs.addTab("Engineers", new EngineersPanel());
        tabs.addTab("Services", new ServicesPanel());
        tabs.addTab("Projects", new ProjectsPanel());
        tabs.addTab("Invoices", new InvoicesPanel());
        tabs.addTab("Queries", new QueriesPanel());
        if (initialTab >= 0 && initialTab < tabs.getTabCount()) {
            tabs.setSelectedIndex(initialTab);
        }

        String dbFile = new File(System.getProperty("cyintell.db.url", "db/cyintell.odb"))
                .getAbsolutePath();
        JLabel statusBar = new JLabel(" ObjectDB file: " + dbFile + "   |   ObjectDB 2.9 / JPA 2.1");
        statusBar.setBorder(BorderFactory.createEmptyBorder(4, 6, 4, 6));

        JMenuBar menuBar = new JMenuBar();
        JMenu file = new JMenu("File");
        JMenuItem exit = new JMenuItem("Exit");
        exit.addActionListener((ActionEvent e) -> dispose());
        file.add(exit);
        JMenu help = new JMenu("Help");
        JMenuItem about = new JMenuItem("About");
        about.addActionListener((ActionEvent e) -> Ui.info(this,
                "IS421 Object Oriented Database project\n\n"
              + "Cyintell IT infrastructure and security contracting\n"
              + "Java 17, JPA 2.1, ObjectDB 2.9, Swing\n\n"
              + "Entities: Client, Engineer, ServiceItem, Project, Invoice, Payment"));
        help.add(about);
        menuBar.add(file);
        menuBar.add(help);
        setJMenuBar(menuBar);

        setLayout(new BorderLayout());
        add(tabs, BorderLayout.CENTER);
        add(statusBar, BorderLayout.SOUTH);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1180, 780);
        setMinimumSize(new Dimension(900, 600));
        setLocationRelativeTo(null);
        SwingUtilities.invokeLater(tabs::requestFocus);
    }
}
