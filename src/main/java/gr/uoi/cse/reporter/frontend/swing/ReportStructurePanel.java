package gr.uoi.cse.reporter.frontend.swing;

import java.awt.BorderLayout;
import java.util.List;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

/**
 * Right-hand panel showing the ordered structure of the selected report.
 */
public class ReportStructurePanel extends JPanel {

    private static final long serialVersionUID = 1L;

    private final JLabel titleLabel;
    private final DefaultTableModel tableModel;
    private final JTable table;

    public ReportStructurePanel() {

        setLayout(new BorderLayout(5, 5));

        titleLabel = new JLabel("No report selected");

        tableModel = new DefaultTableModel(
                new Object[] {"InfoUnit ID", "Description"},
                0) {

            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);
        table.setFillsViewportHeight(true);

        add(titleLabel, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
    }

    public void showReport(UiReport report, List<UiInfoUnit> infoUnits) {

        tableModel.setRowCount(0);

        if (report == null) {
            titleLabel.setText("No report selected");
            return;
        }

        titleLabel.setText(
                report.getName()
                + " — "
                + report.getInfoUnitCount()
                + " InfoUnit(s)");

        for (UiInfoUnit unit : infoUnits) {
            tableModel.addRow(new Object[] {
                    unit.getId(),
                    unit.getDescription()
            });
        }
    }

    public String getSelectedInfoUnitId() {

        int row = table.getSelectedRow();

        if (row < 0) {
            return null;
        }

        Object id = tableModel.getValueAt(row, 0);
        return id == null ? null : id.toString();
    }
}
