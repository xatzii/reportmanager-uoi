package gr.uoi.cse.reporter.input.request;

/** Request for the creation of a new empty report. */
public class CreateReportRequest {
    private final String name;

    public CreateReportRequest(String name) {
        this.name = name;
    }

    public String getName() { return name; }
}
