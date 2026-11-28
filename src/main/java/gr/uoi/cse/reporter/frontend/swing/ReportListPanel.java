package gr.uoi.cse.reporter.frontend.swing;

import java.awt.BorderLayout;
import java.util.List;

import javax.swing.DefaultListModel;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ListSelectionModel;

/**
 * Left-hand panel containing all currently known reports.
 */
public class ReportListPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    private final DefaultListModel<UiReport> model;
    private final JList<UiReport> reportList;

    public ReportListPanel() {

        setLayout(new BorderLayout(5, 5));

        model = new DefaultListModel<UiReport>();
        reportList = new JList<UiReport>(model);
        reportList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        add(new JLabel("Reports"), BorderLayout.NORTH);
        add(new JScrollPane(reportList), BorderLayout.CENTER);
    }

    public void setReports(List<UiReport> reports) {

        String selectedId = getSelectedReportId();

        model.clear();

        for (UiReport report : reports) {
            model.addElement(report);
        }

        /*
         * Preserve the selection after a refresh whenever possible.
         */
        if (selectedId != null) {
            selectReport(selectedId);
        }
    }

    public JList<UiReport> getReportList() {
        return reportList;
    }

    public UiReport getSelectedReport() {
        return reportList.getSelectedValue();
    }

    public String getSelectedReportId() {

        UiReport report = getSelectedReport();
        return report == null ? null : report.getId();
    }

    public void selectReport(String reportId) {

        for (int i = 0; i < model.getSize(); i++) {
            UiReport report = model.getElementAt(i);

            if (report.getId().equals(reportId)) {
                reportList.setSelectedIndex(i);
                return;
            }
        }
    }
}
