package gr.uoi.cse.reporter.frontend.console;

import gr.uoi.cse.reporter.input.init.ReportManagerFactory;
import gr.uoi.cse.reporter.input.port.IReportManager;
import gr.uoi.cse.reporter.input.request.AddImageInfoUnitRequest;
import gr.uoi.cse.reporter.input.request.AddTableInfoUnitRequest;
import gr.uoi.cse.reporter.input.request.AddTextInfoUnitRequest;
import gr.uoi.cse.reporter.input.request.AddTitleInfoUnitRequest;
import gr.uoi.cse.reporter.input.request.CreateReportRequest;
import gr.uoi.cse.reporter.input.request.ExportFilteredReportRequest;
import gr.uoi.cse.reporter.input.request.ExportReportRequest;
import gr.uoi.cse.reporter.input.request.GetReportContentsRequest;
import gr.uoi.cse.reporter.input.request.ExportReportRequest.ExportFormat;
import gr.uoi.cse.reporter.input.result.ExportResult;
import gr.uoi.cse.reporter.input.result.OperationResult;
import gr.uoi.cse.reporter.input.result.ReportContentsResult;
import gr.uoi.cse.reporter.input.result.InfoUnitSummary;
import gr.uoi.cse.reporter.input.result.ReportListResult;
import gr.uoi.cse.reporter.input.result.ReportSummary;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.List;

/**
 * Non-interactive client that constructs a complete sample report only through
 * the public input API. Creation dates are deliberately not supplied by the
 * client; the back end assigns them automatically when information units are
 * created.
 */
public class SampleReportClient {
    private static final String REPORT_NAME =
            "A report on several climate data (with advice on data visualization)";
    private static final String TARGET_PATH = "target/sample-output";

    public static void main(String[] args) {
        IReportManager reportManager = ReportManagerFactory.createReportManager();
        new SampleReportClient().createCompleteSample(reportManager);
    }

    public void createCompleteSample(IReportManager reportManager) {
        File reportFolder = createReportFolder(TARGET_PATH);
        String chartPath = copyResourceToReportFolder(
                "sample-report/temperature-chart.png", reportFolder);
        String messageChartPath = copyResourceToReportFolder(
                "sample-report/temperature-chart-message.png", reportFolder);

        requireSuccess(reportManager.createReport(new CreateReportRequest(REPORT_NAME)));
        String reportId = findReportId(reportManager, REPORT_NAME);

        addTitleInfoUnit(reportManager, reportId,
                "Text Slides", Arrays.asList("storytelling", "text"));

        addTextInfoUnit(reportManager, reportId,
                "WHAT is the key message?",
                Arrays.asList("key-message", "storytelling"),
                "Before preparing the details, decide what the audience should remember "
                + "and which decision or action you want them to make.");

        addTextInfoUnit(reportManager, reportId,
                "Big Idea", Arrays.asList("big-idea", "storytelling"),
                "Use a single, complete but not oversized sentence that explains the key "
                + "message and, where appropriate, explicitly asks for the intended action.");

        addTextInfoUnit(reportManager, reportId,
                "3-minute talk", Arrays.asList("elevator-talk", "storytelling"),
                "Structure: key message; context and key findings that support it; "
                + "then repeat the key message.");

        addTitleInfoUnit(reportManager, reportId,
                "Table Slides", Arrays.asList("tables", "design"));

        String[][] tableChecklist = {
            {"Design aspect", "Advice"},
            {"Vertical alignment", "Keep aligned, always"},
            {"Horizontal alignment", "Numbers right; text left; dates equi-spaced"},
            {"Units and precision", "Show units and keep only necessary precision"},
            {"Boxes, grids and rules", "Limit to the minimum"},
            {"Whitespace", "Use whitespace generously"},
            {"Order", "Use natural order when one exists"}
        };
        addTableInfoUnit(reportManager, reportId,
                "Table Aesthetics Checklist", Arrays.asList("tables", "aesthetics"),
                tableChecklist);

        String[][] designSummary = {
            {"Principle", "Advice"},
            {"Main message", "Remove anything that does not support it"},
            {"Distractions", "Push to background, remove, or aggregate"},
            {"Highlight strategically", "Emphasize the visual core of the message"},
            {"Visual hierarchy", "Group, prioritize and sequence components"},
            {"Text", "Use text to explain and reinforce the message"}
        };
        addTableInfoUnit(reportManager, reportId,
                "Summary of Slide Design", Arrays.asList("slides", "design"), designSummary);

        addTitleInfoUnit(reportManager, reportId,
                "Image Slides", Arrays.asList("images", "charts"));

        addImageInfoUnit(reportManager, reportId,
                "A typical chart, reporting data...",
                Arrays.asList("climate", "temperature", "chart"),
                chartPath, "Surface temperature change for Greece and the world.");

        addImageInfoUnit(reportManager, reportId,
                "...and a chart passing a message via the title",
                Arrays.asList("climate", "temperature", "explanatory"),
                messageChartPath, "The same data, now accompanied by an explicit message.");

        addTitleInfoUnit(reportManager, reportId,
                "Summary (always have one)", Arrays.asList("summary"));

        addTextInfoUnit(reportManager, reportId,
                "Summary", Arrays.asList("summary", "storytelling"),
                "Be clear about WHO the audience is and WHY the story is told, WHAT the "
                + "key message is, and HOW the message will be delivered. Plan beforehand, "
                + "and keep the key message explicit.");

        printReportStructure(reportManager, reportId);
        exportCompleteReports(reportManager, reportId, reportFolder);
        exportFilteredReports(reportManager, reportId, reportFolder);
    }

    private void addTitleInfoUnit(IReportManager manager, String reportId,
            String title, List<String> tags) {
        requireSuccess(manager.addTitleInfoUnit(
                new AddTitleInfoUnitRequest(reportId, title, tags)));
    }

    private void addTextInfoUnit(IReportManager manager, String reportId,
            String title, List<String> tags, String text) {
        requireSuccess(manager.addTextInfoUnit(
                new AddTextInfoUnitRequest(reportId, title, tags, text)));
    }

    private void addTableInfoUnit(IReportManager manager, String reportId,
            String title, List<String> tags, String[][] tableData) {
        requireSuccess(manager.addTableInfoUnit(
                new AddTableInfoUnitRequest(reportId, title, tags, tableData)));
    }

    private void addImageInfoUnit(IReportManager manager, String reportId,
            String title, List<String> tags, String imagePath, String caption) {
        requireSuccess(manager.addImageInfoUnit(
                new AddImageInfoUnitRequest(reportId, title, tags, imagePath, caption)));
    }

    private void printReportStructure(IReportManager manager, String reportId) {
        ReportContentsResult result = manager.getReportContents(
                new GetReportContentsRequest(reportId));
        if (!result.isSuccessful()) {
            throw new IllegalStateException(result.getErrorCode() + ": " + result.getMessage());
        }

        System.out.println("Report structure: " + result.getReportName());
        for (InfoUnitSummary infoUnit : result.getInfoUnits()) {
            System.out.println("  " + infoUnit.getId() + "  " + infoUnit.getDescription());
        }
    }

    private void exportCompleteReports(IReportManager manager, String reportId,
            File outputDirectory) {
        ExportResult pptx = manager.exportReport(new ExportReportRequest(
                reportId, ExportFormat.POWERPOINT,
                new File(outputDirectory, "sample-report.pptx").getPath()));
        requireExportSuccess(pptx);

        ExportResult html = manager.exportReport(new ExportReportRequest(
                reportId, ExportFormat.HTML,
                new File(outputDirectory, "sample-report.html").getPath()));
        requireExportSuccess(html);
    }

    private void exportFilteredReports(IReportManager manager, String reportId,
            File outputDirectory) {
        List<String> filterTags = Arrays.asList("climate", "temperature");

        ExportResult pptx = manager.exportFilteredReport(new ExportFilteredReportRequest(
                reportId, ExportFormat.POWERPOINT, filterTags,
                new File(outputDirectory, "sample-report-filtered.pptx").getPath()));
        requireExportSuccess(pptx);

        ExportResult html = manager.exportFilteredReport(new ExportFilteredReportRequest(
                reportId, ExportFormat.HTML, filterTags,
                new File(outputDirectory, "sample-report-filtered.html").getPath()));
        requireExportSuccess(html);

        System.out.println("Complete and filtered sample reports created in: "
                + outputDirectory.getPath());
    }

    private String findReportId(IReportManager manager, String reportName) {
        ReportListResult result = manager.getReports();
        if (!result.isSuccessful()) throw new IllegalStateException(result.getMessage());
        for (ReportSummary report : result.getReports()) {
            if (reportName.equals(report.getName())) return report.getId();
        }
        throw new IllegalStateException("The newly created report was not found.");
    }

    private File createReportFolder(String targetPath) {
        File folder = new File(targetPath);
        if (!folder.exists() && !folder.mkdirs()) {
            throw new IllegalStateException("Could not create report folder: " + folder.getAbsolutePath());
        }
        return folder;
    }

    private String copyResourceToReportFolder(String resourceName, File reportFolder) {
        String fileName = new File(resourceName).getName();
        File destination = new File(reportFolder, fileName);
        try (InputStream input = SampleReportClient.class.getClassLoader().getResourceAsStream(resourceName)) {
            if (input == null) throw new IllegalStateException("Missing resource: " + resourceName);
            Files.copy(input, destination.toPath(), StandardCopyOption.REPLACE_EXISTING);
            return destination.getPath();
        } catch (IOException e) {
            throw new IllegalStateException("Could not copy resource: " + resourceName, e);
        }
    }

    private void requireSuccess(OperationResult result) {
        if (!result.isSuccessful()) {
            throw new IllegalStateException(result.getErrorCode() + ": " + result.getMessage());
        }
    }

    private void requireExportSuccess(ExportResult result) {
        if (!result.isSuccessful()) {
            throw new IllegalStateException(result.getErrorCode() + ": " + result.getMessage());
        }
    }
}
