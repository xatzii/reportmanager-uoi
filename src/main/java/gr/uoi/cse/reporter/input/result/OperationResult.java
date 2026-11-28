package gr.uoi.cse.reporter.input.result;

/** Result of an operation that does not need to return additional data. */
public class OperationResult {
    private final boolean successful;
    private final ErrorCode errorCode;
    private final String message;

    public OperationResult(boolean successful, ErrorCode errorCode, String message) {
        this.successful = successful;
        this.errorCode = errorCode;
        this.message = message;
    }

    public static OperationResult success(String message) {
        return new OperationResult(true, ErrorCode.NONE, message);
    }

    public static OperationResult failure(ErrorCode code, String message) {
        return new OperationResult(false, code, message);
    }

    public boolean isSuccessful() { return successful; }
    public ErrorCode getErrorCode() { return errorCode; }
    public String getMessage() { return message; }
}
