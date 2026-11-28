package gr.uoi.cse.reporter.frontend.swing;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Entry point for the optional Swing front end.
 */
public class ReportManagerSwingApp {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            try {
                UIManager.setLookAndFeel(
                        UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                /*
                 * The default Swing look-and-feel is perfectly adequate
                 * if the operating-system look-and-feel is unavailable.
                 */
            }

            new ReportManagerFrame().setVisible(true);
        });
    }
}
