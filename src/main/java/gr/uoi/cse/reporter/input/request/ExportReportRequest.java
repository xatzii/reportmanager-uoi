package gr.uoi.cse.reporter.input.request;

/** Request for exporting a complete existing report to an external document. */
public class ExportReportRequest {

    /** Export formats currently exposed by the public input API. */
    public enum ExportFormat {
        POWERPOINT,
        HTML
    }

    private final String reportId;
    private final ExportFormat format;
    private final String outputPath;

    public ExportReportRequest(String reportId, ExportFormat format, String outputPath) {
        this.reportId = reportId;
        this.format = format;
        this.outputPath = outputPath;
    }

    public String getReportId() { return reportId; }
    public ExportFormat getFormat() { return format; }
    public String getOutputPath() { return outputPath; }
}
