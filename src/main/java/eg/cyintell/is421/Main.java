package eg.cyintell.is421;

import eg.cyintell.is421.db.Db;
import eg.cyintell.is421.ui.MainFrame;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/** Starts the desktop application. */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        int initialTab = 0;
        for (String arg : args) {
            if (arg.startsWith("--tab=")) {
                try {
                    initialTab = Integer.parseInt(arg.substring("--tab=".length()));
                } catch (NumberFormatException ignored) {
                    initialTab = 0;
                }
            }
        }
        final int tab = initialTab;
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                // the cross platform look and feel is fine too
            }
            MainFrame frame = new MainFrame(tab);
            frame.setVisible(true);
        });
        Runtime.getRuntime().addShutdownHook(new Thread(Db::shutdown));
    }
}
