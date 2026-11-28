package gr.uoi.cse.reporter.input.init;

import gr.uoi.cse.reporter.input.port.IReportManager;

/**
 * Creates report-manager implementations for front-end clients.
 * <p>
 * Clients use this factory together with the {@link IReportManager} contract
 * and therefore do not need to know the concrete classes of the back-end.
 * </p>
 * <p>
 * Complete this factory so that it creates and returns your concrete
 * implementation of {@code IReportManager}. The concrete implementation
 * must be placed outside the {@code input} package.
 * </p>
 */
public class ReportManagerFactory {

    /**
     * Creates the report-management engine used by front-end clients.
     *
     * @return a ready-to-use implementation of {@link IReportManager}
     */
    public static IReportManager createReportManager() {
        /*
         * TODO: Replace the placeholder below with the creation of your
         * concrete IReportManager implementation.
         *
         * Example form (the actual class/package name is your design choice):
         *     return new YourReportManagerImplementation();
         */
        return null;
    }
}
