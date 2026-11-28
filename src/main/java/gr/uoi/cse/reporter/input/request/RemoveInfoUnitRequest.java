package gr.uoi.cse.reporter.input.request;

/** Request for removing one information unit from a report. */
public class RemoveInfoUnitRequest {
    private final String reportId;
    private final String infoUnitId;

    public RemoveInfoUnitRequest(String reportId, String infoUnitId) {
        this.reportId = reportId;
        this.infoUnitId = infoUnitId;
    }

    public String getReportId() { return reportId; }
    public String getInfoUnitId() { return infoUnitId; }
}
