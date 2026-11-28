package gr.uoi.cse.reporter.frontend.swing;

import java.awt.Component;
import java.awt.GridLayout;
import java.io.File;

import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.filechooser.FileNameExtensionFilter;

/**
 * Small modal input dialogs used by the Swing client.
 *
 * <p>The methods return plain Swing-side values. They deliberately contain no
 * knowledge of IReportManager or public API request/result classes.</p>
 */
public final class SwingDialogs {

    private SwingDialogs() {
        // Utility class.
    }

    public static String askReportName(Component parent) {

        JTextField name = new JTextField(25);

        int option = JOptionPane.showConfirmDialog(
                parent,
                fieldPanel("Report name:", name),
                "Create Report",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);

        return option == JOptionPane.OK_OPTION
                ? name.getText()
                : null;
    }

    public static String[] askTitleInfoUnit(Component parent) {

        JTextField title = new JTextField(25);
        JTextField tags = new JTextField(25);

        JPanel panel = new JPanel(new GridLayout(0, 1, 4, 4));
        panel.add(new JLabel("Title:"));
        panel.add(title);
        panel.add(new JLabel("Tags (comma-separated):"));
        panel.add(tags);

        int option = JOptionPane.showConfirmDialog(
                parent,
                panel,
                "Add Title InfoUnit",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);

        if (option != JOptionPane.OK_OPTION) {
            return null;
        }

        return new String[] {title.getText(), tags.getText()};
    }

    public static String[] askTextInfoUnit(Component parent) {

        JTextField title = new JTextField(25);
        JTextArea text = new JTextArea(8, 32);
        JTextField tags = new JTextField(25);

        JPanel panel = new JPanel(new GridLayout(0, 1, 4, 4));
        panel.add(new JLabel("Title:"));
        panel.add(title);
        panel.add(new JLabel("Text:"));
        panel.add(new JScrollPane(text));
        panel.add(new JLabel("Tags (comma-separated):"));
        panel.add(tags);

        int option = JOptionPane.showConfirmDialog(
                parent,
                panel,
                "Add Text InfoUnit",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);

        if (option != JOptionPane.OK_OPTION) {
            return null;
        }

        return new String[] {
                title.getText(),
                text.getText(),
                tags.getText()
        };
    }

    public static String[] askImageInfoUnit(Component parent) {

        JTextField title = new JTextField(25);
        JTextField path = new JTextField(25);
        JTextField caption = new JTextField(25);
        JTextField tags = new JTextField(25);

        javax.swing.JButton browse = new javax.swing.JButton("Choose image...");

        browse.addActionListener(event -> {
            JFileChooser chooser = new JFileChooser();

            if (chooser.showOpenDialog(parent) == JFileChooser.APPROVE_OPTION) {
                path.setText(chooser.getSelectedFile().getAbsolutePath());
            }
        });

        JPanel panel = new JPanel(new GridLayout(0, 1, 4, 4));
        panel.add(new JLabel("Title:"));
        panel.add(title);
        panel.add(new JLabel("Image file:"));
        panel.add(path);
        panel.add(browse);
        panel.add(new JLabel("Caption:"));
        panel.add(caption);
        panel.add(new JLabel("Tags (comma-separated):"));
        panel.add(tags);

        int option = JOptionPane.showConfirmDialog(
                parent,
                panel,
                "Add Image InfoUnit",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);

        if (option != JOptionPane.OK_OPTION) {
            return null;
        }

        return new String[] {
                title.getText(),
                path.getText(),
                caption.getText(),
                tags.getText()
        };
    }

    public static String[] askTableInfoUnit(Component parent) {

        JTextField title = new JTextField(25);
        JTextField path = new JTextField(25);
        JTextField tags = new JTextField(25);

        javax.swing.JButton browse = new javax.swing.JButton("Choose TSV file...");

        browse.addActionListener(event -> {
            JFileChooser chooser = new JFileChooser();
            chooser.setFileFilter(
                    new FileNameExtensionFilter(
                            "Tab-separated text (*.tsv, *.txt)",
                            "tsv",
                            "txt"));

            if (chooser.showOpenDialog(parent) == JFileChooser.APPROVE_OPTION) {
                path.setText(chooser.getSelectedFile().getAbsolutePath());
            }
        });

        JPanel panel = new JPanel(new GridLayout(0, 1, 4, 4));
        panel.add(new JLabel("Title:"));
        panel.add(title);
        panel.add(new JLabel("TSV file:"));
        panel.add(path);
        panel.add(browse);
        panel.add(new JLabel("Tags (comma-separated):"));
        panel.add(tags);

        int option = JOptionPane.showConfirmDialog(
                parent,
                panel,
                "Add Table InfoUnit",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);

        if (option != JOptionPane.OK_OPTION) {
            return null;
        }

        return new String[] {
                title.getText(),
                path.getText(),
                tags.getText()
        };
    }

    /**
     * Returns {format, outputPath}, or null when the dialog is cancelled.
     */
    public static String[] askExport(Component parent, boolean filtered) {

        JComboBox<String> format =
                new JComboBox<String>(new String[] {"POWERPOINT", "HTML"});

        JTextField path = new JTextField(25);
        JTextField tags = new JTextField(25);

        javax.swing.JButton browse = new javax.swing.JButton("Choose output file...");

        browse.addActionListener(event -> {

            JFileChooser chooser = new JFileChooser();
            chooser.setSelectedFile(
                    new File(format.getSelectedItem().equals("HTML")
                            ? "report.html"
                            : "report.pptx"));

            if (chooser.showSaveDialog(parent) == JFileChooser.APPROVE_OPTION) {
                path.setText(chooser.getSelectedFile().getAbsolutePath());
            }
        });

        JPanel panel = new JPanel(new GridLayout(0, 1, 4, 4));
        panel.add(new JLabel("Format:"));
        panel.add(format);
        panel.add(new JLabel("Output file:"));
        panel.add(path);
        panel.add(browse);

        if (filtered) {
            panel.add(new JLabel("Filter tags (comma-separated):"));
            panel.add(tags);
        }

        int option = JOptionPane.showConfirmDialog(
                parent,
                panel,
                filtered ? "Export Filtered Report" : "Export Report",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);

        if (option != JOptionPane.OK_OPTION) {
            return null;
        }

        if (filtered) {
            return new String[] {
                    format.getSelectedItem().toString(),
                    path.getText(),
                    tags.getText()
            };
        }

        return new String[] {
                format.getSelectedItem().toString(),
                path.getText()
        };
    }

    private static JPanel fieldPanel(String label, JTextField field) {

        JPanel panel = new JPanel(new GridLayout(0, 1, 4, 4));
        panel.add(new JLabel(label));
        panel.add(field);
        return panel;
    }
}
