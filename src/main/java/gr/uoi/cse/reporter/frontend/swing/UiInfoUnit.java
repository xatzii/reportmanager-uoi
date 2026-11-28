package gr.uoi.cse.reporter.frontend.swing;

/**
 * Minimal information-unit information used by Swing widgets.
 */
public class UiInfoUnit {

    private final String id;
    private final String description;

    public UiInfoUnit(String id, String description) {
        this.id = id;
        this.description = description;
    }

    public String getId() {
        return id;
    }

    public String getDescription() {
        return description;
    }
}
