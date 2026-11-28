package gr.uoi.cse.reporter.input.request;

/**
 * Request for the read-only structure of one existing report.
 * <p>
 * The request contains only the identifier of the report whose information
 * units should be summarized for a client.
 * </p>
 */
public class GetReportContentsRequest {
    private final String reportId;

    public GetReportContentsRequest(String reportId) {
        this.reportId = reportId;
    }

    public String getReportId() {
        return reportId;
    }
}
