package gr.uoi.cse.reporter.input.result;

/** Read-only summary of one report, returned as part of a {@link ReportListResult}. */
public class ReportSummary {
    private final String id;
    private final String name;
    private final int infoUnitCount;

    public ReportSummary(String id, String name, int infoUnitCount) {
        this.id = id;
        this.name = name;
        this.infoUnitCount = infoUnitCount;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public int getInfoUnitCount() { return infoUnitCount; }
}
