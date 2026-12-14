package gr.uoi.cse.reporter.storage;

public class DuplicateReportException extends RuntimeException  {
	
	private final String reportId;
	
	public DuplicateReportException(String reportId) {
		super("A report with id already exists: " + reportId);
		this.reportId = reportId;
	}

	public String getReportId() {
		return reportId;
	}
}
