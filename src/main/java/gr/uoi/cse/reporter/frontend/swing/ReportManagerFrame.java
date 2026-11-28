package gr.uoi.cse.reporter.frontend.swing;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.util.List;

import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JSplitPane;
import javax.swing.SwingUtilities;

/**
 * Main Swing window for the Report Manager.
 *
 * <p>The frame itself knows only the SwingController and Swing-side helper
 * classes. It does not create public API request objects and does not inspect
 * back-end/domain objects.</p>
 */
public class ReportManagerFrame extends JFrame {

    private static final long serialVersionUID = 1L;

    private final SwingController controller;
    private final ReportListPanel reportListPanel;
    private final ReportStructurePanel reportStructurePanel;

    public ReportManagerFrame() {

        super("Report Manager");

        controller = new SwingController();
        reportListPanel = new ReportListPanel();
        reportStructurePanel = new ReportStructurePanel();

        buildWindow();
        buildMenu();
        connectEvents();

        refreshReports();
    }

    private void buildWindow() {

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        reportListPanel.setPreferredSize(new Dimension(260, 500));

        JSplitPane splitPane = new JSplitPane(
                JSplitPane.HORIZONTAL_SPLIT,
                reportListPanel,
                reportStructurePanel);

        splitPane.setResizeWeight(0.30);

        add(splitPane, BorderLayout.CENTER);

        setSize(900, 560);
        setLocationRelativeTo(null);
    }

    private void buildMenu() {

        JMenuBar menuBar = new JMenuBar();

        JMenu reportMenu = new JMenu("Report");
        JMenuItem createReport = new JMenuItem("New Report...");
        JMenuItem refresh = new JMenuItem("Refresh");
        JMenuItem exit = new JMenuItem("Exit");

        createReport.addActionListener(event -> createReport());
        refresh.addActionListener(event -> refreshReports());
        exit.addActionListener(event -> dispose());

        reportMenu.add(createReport);
        reportMenu.add(refresh);
        reportMenu.addSeparator();
        reportMenu.add(exit);

        JMenu infoUnitMenu = new JMenu("InfoUnit");

        JMenuItem addTitle = new JMenuItem("Add Title...");
        JMenuItem addText = new JMenuItem("Add Text...");
        JMenuItem addImage = new JMenuItem("Add Image...");
        JMenuItem addTable = new JMenuItem("Add Table from TSV...");
        JMenuItem remove = new JMenuItem("Remove Selected InfoUnit");

        addTitle.addActionListener(event -> addTitleInfoUnit());
        addText.addActionListener(event -> addTextInfoUnit());
        addImage.addActionListener(event -> addImageInfoUnit());
        addTable.addActionListener(event -> addTableInfoUnit());
        remove.addActionListener(event -> removeSelectedInfoUnit());

        infoUnitMenu.add(addTitle);
        infoUnitMenu.add(addText);
        infoUnitMenu.add(addImage);
        infoUnitMenu.add(addTable);
        infoUnitMenu.addSeparator();
        infoUnitMenu.add(remove);

        JMenu exportMenu = new JMenu("Export");

        JMenuItem export = new JMenuItem("Export Report...");
        JMenuItem exportFiltered = new JMenuItem("Export Filtered Report...");

        export.addActionListener(event -> exportReport(false));
        exportFiltered.addActionListener(event -> exportReport(true));

        exportMenu.add(export);
        exportMenu.add(exportFiltered);

        menuBar.add(reportMenu);
        menuBar.add(infoUnitMenu);
        menuBar.add(exportMenu);

        setJMenuBar(menuBar);
    }

    private void connectEvents() {

        reportListPanel.getReportList().addListSelectionListener(event -> {

            if (!event.getValueIsAdjusting()) {
                refreshSelectedReport();
            }
        });
    }

    private void refreshReports() {

        List<UiReport> reports = controller.getReports();
        reportListPanel.setReports(reports);

        if (reportListPanel.getSelectedReport() == null && !reports.isEmpty()) {
            reportListPanel.getReportList().setSelectedIndex(0);
        }

        refreshSelectedReport();
    }

    private void refreshSelectedReport() {

        UiReport report = reportListPanel.getSelectedReport();

        if (report == null) {
            reportStructurePanel.showReport(null, java.util.Collections.emptyList());
            return;
        }

        List<UiInfoUnit> infoUnits =
                controller.getReportContents(report.getId());

        reportStructurePanel.showReport(report, infoUnits);
    }

    private void createReport() {

        String name = SwingDialogs.askReportName(this);

        if (name == null) {
            return;
        }

        showResult(controller.createReport(name), true);
    }

    private void addTitleInfoUnit() {

        String reportId = requireSelectedReport();

        if (reportId == null) {
            return;
        }

        String[] values = SwingDialogs.askTitleInfoUnit(this);

        if (values == null) {
            return;
        }

        showResult(
                controller.addTitleInfoUnit(
                        reportId,
                        values[0],
                        values[1]),
                true);
    }

    private void addTextInfoUnit() {

        String reportId = requireSelectedReport();

        if (reportId == null) {
            return;
        }

        String[] values = SwingDialogs.askTextInfoUnit(this);

        if (values == null) {
            return;
        }

        showResult(
                controller.addTextInfoUnit(
                        reportId,
                        values[0],
                        values[1],
                        values[2]),
                true);
    }

    private void addImageInfoUnit() {

        String reportId = requireSelectedReport();

        if (reportId == null) {
            return;
        }

        String[] values = SwingDialogs.askImageInfoUnit(this);

        if (values == null) {
            return;
        }

        showResult(
                controller.addImageInfoUnit(
                        reportId,
                        values[0],
                        values[1],
                        values[2],
                        values[3]),
                true);
    }

    private void addTableInfoUnit() {

        String reportId = requireSelectedReport();

        if (reportId == null) {
            return;
        }

        String[] values = SwingDialogs.askTableInfoUnit(this);

        if (values == null) {
            return;
        }

        showResult(
                controller.addTableInfoUnit(
                        reportId,
                        values[0],
                        values[1],
                        values[2]),
                true);
    }

    private void removeSelectedInfoUnit() {

        String reportId = requireSelectedReport();

        if (reportId == null) {
            return;
        }

        String infoUnitId = reportStructurePanel.getSelectedInfoUnitId();

        if (infoUnitId == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "Select an InfoUnit in the right-hand table first.",
                    "No InfoUnit selected",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        int answer = JOptionPane.showConfirmDialog(
                this,
                "Remove InfoUnit " + infoUnitId + "?",
                "Confirm removal",
                JOptionPane.YES_NO_OPTION);

        if (answer != JOptionPane.YES_OPTION) {
            return;
        }

        showResult(
                controller.removeInfoUnit(reportId, infoUnitId),
                true);
    }

    private void exportReport(boolean filtered) {

        String reportId = requireSelectedReport();

        if (reportId == null) {
            return;
        }

        String[] values = SwingDialogs.askExport(this, filtered);

        if (values == null) {
            return;
        }

        UiActionResult result;

        if (filtered) {
            result = controller.exportFilteredReport(
                    reportId,
                    values[0],
                    values[1],
                    values[2]);
        } else {
            result = controller.exportReport(
                    reportId,
                    values[0],
                    values[1]);
        }

        showResult(result, false);
    }

    private String requireSelectedReport() {

        String reportId = reportListPanel.getSelectedReportId();

        if (reportId == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "Select a report first.",
                    "No report selected",
                    JOptionPane.WARNING_MESSAGE);
        }

        return reportId;
    }

    private void showResult(UiActionResult result, boolean refreshAfterSuccess) {

        JOptionPane.showMessageDialog(
                this,
                result.getMessage(),
                result.isSuccessful() ? "Success" : "Operation failed",
                result.isSuccessful()
                        ? JOptionPane.INFORMATION_MESSAGE
                        : JOptionPane.ERROR_MESSAGE);

        if (result.isSuccessful() && refreshAfterSuccess) {
            SwingUtilities.invokeLater(() -> refreshReports());
        }
    }
}
