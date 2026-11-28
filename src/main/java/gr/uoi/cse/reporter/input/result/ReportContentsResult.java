package gr.uoi.cse.reporter.input.result;

import java.util.ArrayList;
import java.util.List;

/** Result of asking the system for the structure of one report. */
public class ReportContentsResult {
    private final boolean successful;
    private final ErrorCode errorCode;
    private final String message;
    private final String reportId;
    private final String reportName;
    private final List<InfoUnitSummary> infoUnits;

    public ReportContentsResult(boolean successful, ErrorCode errorCode,
            String message, String reportId, String reportName,
            List<InfoUnitSummary> infoUnits) {
        this.successful = successful;
        this.errorCode = errorCode;
        this.message = message;
        this.reportId = reportId;
        this.reportName = reportName;
        this.infoUnits = infoUnits == null
                ? new ArrayList<InfoUnitSummary>()
                : new ArrayList<InfoUnitSummary>(infoUnits);
    }

    public boolean isSuccessful() {
        return successful;
    }

    public ErrorCode getErrorCode() {
        return errorCode;
    }

    public String getMessage() {
        return message;
    }

    public String getReportId() {
        return reportId;
    }

    public String getReportName() {
        return reportName;
    }

    public List<InfoUnitSummary> getInfoUnits() {
        return new ArrayList<InfoUnitSummary>(infoUnits);
    }
}
