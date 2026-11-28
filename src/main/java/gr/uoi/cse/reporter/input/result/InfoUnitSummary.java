package gr.uoi.cse.reporter.input.result;

/**
 * Read-only, front-end friendly summary of one information unit.
 * <p>
 * The public API deliberately exposes only the information-unit identifier and
 * a representative description. Domain-model objects themselves are not
 * returned to clients.
 * </p>
 */
public class InfoUnitSummary {
    private final String id;
    private final String description;

    public InfoUnitSummary(String id, String description) {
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
