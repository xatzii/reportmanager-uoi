package gr.uoi.cse.reporter.frontend.swing;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import gr.uoi.cse.reporter.input.init.ReportManagerFactory;
import gr.uoi.cse.reporter.input.port.IReportManager;
import gr.uoi.cse.reporter.input.request.AddImageInfoUnitRequest;
import gr.uoi.cse.reporter.input.request.AddTableInfoUnitRequest;
import gr.uoi.cse.reporter.input.request.AddTextInfoUnitRequest;
import gr.uoi.cse.reporter.input.request.AddTitleInfoUnitRequest;
import gr.uoi.cse.reporter.input.request.CreateReportRequest;
import gr.uoi.cse.reporter.input.request.ExportFilteredReportRequest;
import gr.uoi.cse.reporter.input.request.ExportReportRequest;
import gr.uoi.cse.reporter.input.request.ExportReportRequest.ExportFormat;
import gr.uoi.cse.reporter.input.request.GetReportContentsRequest;
import gr.uoi.cse.reporter.input.request.RemoveInfoUnitRequest;
import gr.uoi.cse.reporter.input.result.ExportResult;
import gr.uoi.cse.reporter.input.result.InfoUnitSummary;
import gr.uoi.cse.reporter.input.result.OperationResult;
import gr.uoi.cse.reporter.input.result.ReportContentsResult;
import gr.uoi.cse.reporter.input.result.ReportListResult;
import gr.uoi.cse.reporter.input.result.ReportSummary;

/**
 * Front-end controller for the Swing client.
 *
 * <p>This class is the only class of the Swing package that knows the
 * report-management input API. It acts as a small adapter/proxy between Swing
 * widgets and {@link IReportManager}. The rest of the GUI works only with
 * Swing-side helper classes, strings and file paths.</p>
 */
public class SwingController {

    private final IReportManager manager;

    /**
     * Creates a controller connected to the default back-end implementation.
     */
    public SwingController() {
        manager = ReportManagerFactory.createReportManager();
    }

    /**
     * Returns the reports in a Swing-friendly form.
     */
    public List<UiReport> getReports() {

        ReportListResult result = manager.getReports();
        List<UiReport> reports = new ArrayList<UiReport>();

        if (!result.isSuccessful()) {
            return reports;
        }

        for (ReportSummary summary : result.getReports()) {
            reports.add(new UiReport(
                    summary.getId(),
                    summary.getName(),
                    summary.getInfoUnitCount()));
        }

        return reports;
    }

    /**
     * Returns the ordered contents of one report.
     */
    public List<UiInfoUnit> getReportContents(String reportId) {

        List<UiInfoUnit> units = new ArrayList<UiInfoUnit>();

        ReportContentsResult result =
                manager.getReportContents(new GetReportContentsRequest(reportId));

        if (!result.isSuccessful()) {
            return units;
        }

        for (InfoUnitSummary summary : result.getInfoUnits()) {
            units.add(new UiInfoUnit(
                    summary.getId(),
                    summary.getDescription()));
        }

        return units;
    }

    public UiActionResult createReport(String name) {

        OperationResult result =
                manager.createReport(new CreateReportRequest(name));

        return fromOperationResult(result);
    }

    public UiActionResult addTitleInfoUnit(
            String reportId,
            String title,
            String tagsText) {

        OperationResult result = manager.addTitleInfoUnit(
                new AddTitleInfoUnitRequest(
                        reportId,
                        title,
                        parseTags(tagsText)));

        return fromOperationResult(result);
    }

    public UiActionResult addTextInfoUnit(
            String reportId,
            String title,
            String text,
            String tagsText) {

        OperationResult result = manager.addTextInfoUnit(
                new AddTextInfoUnitRequest(
                        reportId,
                        title,
                        parseTags(tagsText),
                        text));

        return fromOperationResult(result);
    }

    public UiActionResult addImageInfoUnit(
            String reportId,
            String title,
            String imagePath,
            String caption,
            String tagsText) {

        OperationResult result = manager.addImageInfoUnit(
                new AddImageInfoUnitRequest(
                        reportId,
                        title,
                        parseTags(tagsText),
                        imagePath,
                        caption));

        return fromOperationResult(result);
    }

    /**
     * Reads a tab-separated text file and sends its cells to the public API.
     *
     * <p>The first line becomes the first row of the table, as required by the
     * project contract. Every line must contain the same number of tab-separated
     * cells; deeper validation is still performed by the back end.</p>
     */
    public UiActionResult addTableInfoUnit(
            String reportId,
            String title,
            String tsvPath,
            String tagsText) {

        try {
            String[][] tableData = readTsvFile(tsvPath);

            OperationResult result = manager.addTableInfoUnit(
                    new AddTableInfoUnitRequest(
                            reportId,
                            title,
                            parseTags(tagsText),
                            tableData));

            return fromOperationResult(result);

        } catch (IOException e) {
            return new UiActionResult(
                    false,
                    "Could not read TSV file: " + e.getMessage());
        }
    }

    public UiActionResult removeInfoUnit(
            String reportId,
            String infoUnitId) {

        OperationResult result = manager.removeInfoUnit(
                new RemoveInfoUnitRequest(reportId, infoUnitId));

        return fromOperationResult(result);
    }

    public UiActionResult exportReport(
            String reportId,
            String formatText,
            String outputPath) {

        ExportFormat format = parseFormat(formatText);

        if (format == null) {
            return new UiActionResult(false, "Unknown export format.");
        }

        ExportResult result = manager.exportReport(
                new ExportReportRequest(reportId, format, outputPath));

        return fromExportResult(result);
    }

    public UiActionResult exportFilteredReport(
            String reportId,
            String formatText,
            String outputPath,
            String tagsText) {

        ExportFormat format = parseFormat(formatText);

        if (format == null) {
            return new UiActionResult(false, "Unknown export format.");
        }

        ExportResult result = manager.exportFilteredReport(
                new ExportFilteredReportRequest(
                        reportId,
                        format,
                        parseTags(tagsText),
                        outputPath));

        return fromExportResult(result);
    }

    private UiActionResult fromOperationResult(OperationResult result) {

        if (result.isSuccessful()) {
            return new UiActionResult(true, result.getMessage());
        }

        return new UiActionResult(
                false,
                result.getErrorCode() + ": " + result.getMessage());
    }

    private UiActionResult fromExportResult(ExportResult result) {

        if (result.isSuccessful()) {
            return new UiActionResult(
                    true,
                    result.getMessage() + "\n" + result.getOutputPath());
        }

        return new UiActionResult(
                false,
                result.getErrorCode() + ": " + result.getMessage());
    }

    /**
     * The GUI accepts tags as a comma-separated string.
     */
    private List<String> parseTags(String tagsText) {

        List<String> tags = new ArrayList<String>();

        if (tagsText == null || tagsText.trim().isEmpty()) {
            return tags;
        }

        for (String token : Arrays.asList(tagsText.split(","))) {
            String tag = token.trim();

            if (!tag.isEmpty()) {
                tags.add(tag);
            }
        }

        return tags;
    }

    private ExportFormat parseFormat(String formatText) {

        if ("POWERPOINT".equalsIgnoreCase(formatText)) {
            return ExportFormat.POWERPOINT;
        }

        if ("HTML".equalsIgnoreCase(formatText)) {
            return ExportFormat.HTML;
        }

        return null;
    }

    private String[][] readTsvFile(String filePath) throws IOException {

        Path path = Paths.get(filePath);
        List<String> lines = Files.readAllLines(path);

        String[][] result = new String[lines.size()][];

        for (int i = 0; i < lines.size(); i++) {
            /*
             * The -1 parameter preserves empty trailing cells.
             */
            result[i] = lines.get(i).split("\t", -1);
        }

        return result;
    }
}
