package gr.uoi.cse.reporter.input.result;

/** Error conditions that may be reported by the public input port. */
public enum ErrorCode {
    NONE,
    INVALID_INPUT,
    DUPLICATE_REPORT_NAME,
    REPORT_NOT_FOUND,
    INFO_UNIT_NOT_FOUND,
    INVALID_INFO_UNIT_DATA,
    UNSUPPORTED_EXPORT_FORMAT,
    EXPORT_FAILED
}
