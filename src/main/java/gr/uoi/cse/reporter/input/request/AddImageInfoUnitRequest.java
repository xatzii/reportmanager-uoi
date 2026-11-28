package gr.uoi.cse.reporter.input.request;

import java.util.List;

/** Request for adding an image information unit to an existing report. */
public class AddImageInfoUnitRequest {
    private final String reportId;
    private final String title;
    private final List<String> tags;
    private final String imagePath;
    private final String caption;

    public AddImageInfoUnitRequest(String reportId, String title, List<String> tags,
            String imagePath, String caption) {
        this.reportId = reportId;
        this.title = title;
        this.tags = tags;
        this.imagePath = imagePath;
        this.caption = caption;
    }

    public String getReportId() { return reportId; }
    public String getTitle() { return title; }
    public List<String> getTags() { return tags; }
    public String getImagePath() { return imagePath; }
    public String getCaption() { return caption; }
}
