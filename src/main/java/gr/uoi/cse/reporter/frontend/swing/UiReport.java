package gr.uoi.cse.reporter.frontend.swing;

/**
 * Minimal report information used by Swing widgets.
 */
public class UiReport {

    private final String id;
    private final String name;
    private final int infoUnitCount;

    public UiReport(String id, String name, int infoUnitCount) {
        this.id = id;
        this.name = name;
        this.infoUnitCount = infoUnitCount;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getInfoUnitCount() {
        return infoUnitCount;
    }

    @Override
    public String toString() {
        return name + " (" + infoUnitCount + ")";
    }
}
