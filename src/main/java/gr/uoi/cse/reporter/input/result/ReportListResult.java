package gr.uoi.cse.reporter.input.result;

import java.util.ArrayList;
import java.util.List;

/** Result of asking the system for the list of existing reports. */
public class ReportListResult {
    private final boolean successful;
    private final ErrorCode errorCode;
    private final String message;
    private final List<ReportSummary> reports;

    public ReportListResult(boolean successful, ErrorCode errorCode, String message,
                            List<ReportSummary> reports) {
        this.successful = successful;
        this.errorCode = errorCode;
        this.message = message;
        this.reports = reports == null ? new ArrayList<ReportSummary>()
                                       : new ArrayList<ReportSummary>(reports);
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

    public List<ReportSummary> getReports() {
        return new ArrayList<ReportSummary>(reports);
    }
}
