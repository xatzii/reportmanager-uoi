package gr.uoi.cse.reporter.input.result;

/** Result of a report-export operation. */
public class ExportResult {
    private final boolean successful;
    private final ErrorCode errorCode;
    private final String message;
    private final String outputPath;

    public ExportResult(boolean successful, ErrorCode errorCode, String message, String outputPath) {
        this.successful = successful;
        this.errorCode = errorCode;
        this.message = message;
        this.outputPath = outputPath;
    }

    public boolean isSuccessful() { return successful; }
    public ErrorCode getErrorCode() { return errorCode; }
    public String getMessage() { return message; }
    public String getOutputPath() { return outputPath; }
}
