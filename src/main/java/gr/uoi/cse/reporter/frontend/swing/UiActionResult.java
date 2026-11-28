package gr.uoi.cse.reporter.frontend.swing;

/**
 * Small Swing-side result object.
 *
 * <p>The graphical user interface does not need to know the public API result
 * classes. The SwingController translates them to this simple type.</p>
 */
public class UiActionResult {

    private final boolean successful;
    private final String message;

    public UiActionResult(boolean successful, String message) {
        this.successful = successful;
        this.message = message;
    }

    public boolean isSuccessful() {
        return successful;
    }

    public String getMessage() {
        return message;
    }
}
