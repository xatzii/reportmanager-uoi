package gr.uoi.cse.reporter.input.port;

import gr.uoi.cse.reporter.input.request.AddImageInfoUnitRequest;
import gr.uoi.cse.reporter.input.request.AddTableInfoUnitRequest;
import gr.uoi.cse.reporter.input.request.AddTextInfoUnitRequest;
import gr.uoi.cse.reporter.input.request.AddTitleInfoUnitRequest;
import gr.uoi.cse.reporter.input.request.CreateReportRequest;
import gr.uoi.cse.reporter.input.request.ExportFilteredReportRequest;
import gr.uoi.cse.reporter.input.request.ExportReportRequest;
import gr.uoi.cse.reporter.input.request.GetReportContentsRequest;
import gr.uoi.cse.reporter.input.request.RemoveInfoUnitRequest;
import gr.uoi.cse.reporter.input.result.ExportResult;
import gr.uoi.cse.reporter.input.result.OperationResult;
import gr.uoi.cse.reporter.input.result.ReportListResult;
import gr.uoi.cse.reporter.input.result.ReportContentsResult;

/**
 * Input-port contract of the report-management system.
 * <p>
 * A front-end component communicates with the remainder of the application
 * through this interface. The contract exposes only request and result
 * classes belonging to the public {@code input} package. Domain-model,
 * repository and exporter implementation classes are deliberately hidden from
 * the caller.
 * </p>
 */
public interface IReportManager {

    /**
     * Creates a new empty report. 
     * 
     * The report is enlisted along with the rest of the created reports.
     *
     * @param request data describing the report to create; must not be null
     * @return a result indicating whether the report was created
     */
    OperationResult createReport(CreateReportRequest request);

    /** @return summary information for all reports currently known to the system */
    ReportListResult getReports();

    /**
     * Returns a read-only summary of the information units contained in one
     * report, preserving their current order.
     *
     * @param request identifies the report whose structure should be returned;
     *        must not be null
     * @return a result containing the report identity and one summary per
     *         information unit, or an appropriate error result
     */
    ReportContentsResult getReportContents(GetReportContentsRequest request);

    /**
     * Adds a title information unit to an existing report. Its creation date is
     * assigned automatically by the back end.
     */
    OperationResult addTitleInfoUnit(AddTitleInfoUnitRequest request);

    /**
     * Adds a text information unit to an existing report. Its creation date is
     * assigned automatically by the back end.
     */
    OperationResult addTextInfoUnit(AddTextInfoUnitRequest request);

    /**
     * Adds an image information unit to an existing report. Its creation date is
     * assigned automatically by the back end.
     */
    OperationResult addImageInfoUnit(AddImageInfoUnitRequest request);

    /**
     * Adds a table information unit to an existing report. Its creation date is
     * assigned automatically by the back end.
     */
    OperationResult addTableInfoUnit(AddTableInfoUnitRequest request);

    /** Removes one information unit from an existing report. */
    OperationResult removeInfoUnit(RemoveInfoUnitRequest request);

    /**
     * Exports the complete report in a prescribed format at a prescribed file.
     */
    ExportResult exportReport(ExportReportRequest request);

    /**
     * Exports a temporary derived report on the basis of a filter over an existing report.
     * 
     * Specifically: Exports a temporary derived report containing the information units that
     * match at least one of the requested tags to prescribed file in a prescribed format. 
     * The original report is not modified and the derived report 
     * is not included in the list of persisted reports, 
     * along with the rest of the complete reports that were created.
     */
    ExportResult exportFilteredReport(ExportFilteredReportRequest request);
}
