package gr.uoi.cse.reporter.input.request;

import java.util.List;

/** Request for adding a table information unit to an existing report. */
public class AddTableInfoUnitRequest {
    private final String reportId;
    private final String title;
    private final List<String> tags;
    private final String[][] tableData;

    public AddTableInfoUnitRequest(String reportId, String title, List<String> tags, String[][] tableData) {
        this.reportId = reportId;
        this.title = title;
        this.tags = tags;
        this.tableData = tableData;
    }

    public String getReportId() { return reportId; }
    public String getTitle() { return title; }
    public List<String> getTags() { return tags; }
    public String[][] getTableData() { return tableData; }
}
