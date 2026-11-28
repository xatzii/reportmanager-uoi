package gr.uoi.cse.reporter.input.request;

import java.util.List;

/** Request for adding a title information unit to an existing report. */
public class AddTitleInfoUnitRequest {
    private final String reportId;
    private final String title;
    private final List<String> tags;

    public AddTitleInfoUnitRequest(String reportId, String title, List<String> tags) {
        this.reportId = reportId;
        this.title = title;
        this.tags = tags;
    }

    public String getReportId() { return reportId; }
    public String getTitle() { return title; }
    public List<String> getTags() { return tags; }
}
