package gr.uoi.cse.reporter.input.request;

import gr.uoi.cse.reporter.input.request.ExportReportRequest.ExportFormat;
import java.util.List;

/**
 * Request for exporting a temporary filtered view of an existing report.
 * <p>
 * An information unit is included when it contains at least one of the
 * requested tags. The original report is not modified and the derived report
 * is not stored in the repository.
 * </p>
 */
public class ExportFilteredReportRequest {
    private final String reportId;
    private final ExportFormat format;
    private final List<String> tags;
    private final String outputPath;

    public ExportFilteredReportRequest(String reportId, ExportFormat format,
            List<String> tags, String outputPath) {
        this.reportId = reportId;
        this.format = format;
        this.tags = tags;
        this.outputPath = outputPath;
    }

    public String getReportId() { return reportId; }
    public ExportFormat getFormat() { return format; }
    public List<String> getTags() { return tags; }
    public String getOutputPath() { return outputPath; }
}
