package gr.uoi.cse.reporter.input.request;

import java.util.List;

/** Request for adding a text information unit to an existing report. */
public class AddTextInfoUnitRequest {
    private final String reportId;
    private final String title;
    private final List<String> tags;
    private final String text;

    public AddTextInfoUnitRequest(String reportId, String title, List<String> tags, String text) {
        this.reportId = reportId;
        this.title = title;
        this.tags = tags;
        this.text = text;
    }

    public String getReportId() { return reportId; }
    public String getTitle() { return title; }
    public List<String> getTags() { return tags; }
    public String getText() { return text; }
}
