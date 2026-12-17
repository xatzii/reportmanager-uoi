package gr.uoi.cse.reporter.service;

import java.util.ArrayList;
import java.util.List;

import gr.uoi.cse.reporter.export.HtmlReportExporter;
import gr.uoi.cse.reporter.export.IReportExporter;
import gr.uoi.cse.reporter.export.PowerPointReportExporter;
import gr.uoi.cse.reporter.input.port.IReportManager;
import gr.uoi.cse.reporter.input.request.AddImageInfoUnitRequest;
import gr.uoi.cse.reporter.input.request.AddTableInfoUnitRequest;
import gr.uoi.cse.reporter.input.request.AddTextInfoUnitRequest;
import gr.uoi.cse.reporter.input.request.AddTitleInfoUnitRequest;
import gr.uoi.cse.reporter.input.request.CreateReportRequest;
import gr.uoi.cse.reporter.input.request.ExportFilteredReportRequest;
import gr.uoi.cse.reporter.input.request.ExportReportRequest;
import gr.uoi.cse.reporter.input.request.ExportReportRequest.ExportFormat;
import gr.uoi.cse.reporter.input.request.GetReportContentsRequest;
import gr.uoi.cse.reporter.input.request.RemoveInfoUnitRequest;
import gr.uoi.cse.reporter.input.result.ErrorCode;
import gr.uoi.cse.reporter.input.result.ExportResult;
import gr.uoi.cse.reporter.input.result.InfoUnitSummary;
import gr.uoi.cse.reporter.input.result.OperationResult;
import gr.uoi.cse.reporter.input.result.ReportContentsResult;
import gr.uoi.cse.reporter.input.result.ReportListResult;
import gr.uoi.cse.reporter.input.result.ReportSummary;
import gr.uoi.cse.reporter.model.InfoUnit;
import gr.uoi.cse.reporter.model.Report;
import gr.uoi.cse.reporter.storage.DuplicateReportException;
import gr.uoi.cse.reporter.storage.IReportRepository;
import gr.uoi.cse.reporter.storage.InMemoryReportRepository;
import gr.uoi.cse.reporter.storage.ReportNotFoundException;

public class ReportManager implements IReportManager {

	private IReportRepository repo;
	private InfoUnitFactory unitFactory;
	private IReportExporter htmlExporter;
	private IReportExporter pptExporter;

	public ReportManager() {
		this.repo = new InMemoryReportRepository();
		this.unitFactory = new InfoUnitFactory();
		this.htmlExporter = new HtmlReportExporter();
		this.pptExporter = new PowerPointReportExporter();
	}

	public ReportManager(IReportRepository repo) {
		this(repo, new HtmlReportExporter(), new PowerPointReportExporter());
	}

	public ReportManager(IReportRepository repo, IReportExporter htmlExporter, IReportExporter pptExporter) {
		if (repo == null) {
			this.repo = new InMemoryReportRepository();
		} else {
			this.repo = repo;
		}
		this.unitFactory = new InfoUnitFactory();
		this.htmlExporter = htmlExporter;
		this.pptExporter = pptExporter;
	}

	public OperationResult createReport(CreateReportRequest req) {
		// elegxos an to request h to onoma einai keno
		if (req == null || req.getName() == null || req.getName().isBlank()) {
			return OperationResult.failure(ErrorCode.INVALID_INPUT, "Report name cannot be empty.");
		}

		String name = req.getName().trim();

		// koitame an yparxei hdh report me auto to onoma
		List<Report> existing = repo.findByName(name);
		if (!existing.isEmpty()) {
			return OperationResult.failure(ErrorCode.DUPLICATE_REPORT_NAME, "Report name already exists.");
		}

		try {
			Report newReport = new Report(name);
			repo.add(newReport);
			return OperationResult.success("Report created.");
		} catch (DuplicateReportException e) {
			return OperationResult.failure(ErrorCode.DUPLICATE_REPORT_NAME, "Report already exists.");
		} catch (IllegalArgumentException e) {
			return OperationResult.failure(ErrorCode.INVALID_INPUT, e.getMessage());
		}
	}

	public ReportListResult getReports() {
		List<Report> allReports = repo.findAll();
		List<ReportSummary> summaries = new ArrayList<>();

		// ftiaxnoume ta summaries gia na mhn steiloume ta kanonika Report sto frontend
		for (int i = 0; i < allReports.size(); i++) {
			Report r = allReports.get(i);
			ReportSummary s = new ReportSummary(r.getId(), r.getName(), r.getInfoUnitCount());
			summaries.add(s);
		}

		return new ReportListResult(true, ErrorCode.NONE, "OK", summaries);
	}

	public ReportContentsResult getReportContents(GetReportContentsRequest req) {
		if (req == null || req.getReportId() == null || req.getReportId().isBlank()) {
			return new ReportContentsResult(false, ErrorCode.INVALID_INPUT, "Invalid report id.", null, null, null);
		}

		String id = req.getReportId();
		Report found = repo.findById(id);

		if (found == null) {
			return new ReportContentsResult(false, ErrorCode.REPORT_NOT_FOUND, "Report not found.", null, null, null);
		}

		List<InfoUnit> units = found.getInfoUnits();
		List<InfoUnitSummary> unitSummaries = new ArrayList<>();

		for (InfoUnit u : units) {
			InfoUnitSummary s = new InfoUnitSummary(u.getId(), u.getDescription());
			unitSummaries.add(s);
		}

		return new ReportContentsResult(true, ErrorCode.NONE, "OK", found.getId(), found.getName(), unitSummaries);
	}

	public OperationResult addTitleInfoUnit(AddTitleInfoUnitRequest req) {
		if (req == null || req.getReportId() == null || req.getReportId().isBlank()) {
			return OperationResult.failure(ErrorCode.INVALID_INPUT, "Invalid request.");
		}

		Report found = repo.findById(req.getReportId());
		if (found == null) {
			return OperationResult.failure(ErrorCode.REPORT_NOT_FOUND, "Report not found.");
		}

		try {
			InfoUnit unit = unitFactory.createTitle(req.getTitle(), req.getTags());
			found.addInfoUnit(unit);
			// prepei update giati to repo gyrnaei antigrafo
			repo.update(found);
			return OperationResult.success("Title added.");
		} catch (IllegalArgumentException e) {
			return OperationResult.failure(ErrorCode.INVALID_INFO_UNIT_DATA, e.getMessage());
		} catch (ReportNotFoundException e) {
			return OperationResult.failure(ErrorCode.REPORT_NOT_FOUND, "Report not found.");
		}
	}

	public OperationResult addTextInfoUnit(AddTextInfoUnitRequest req) {
		if (req == null || req.getReportId() == null || req.getReportId().isBlank()) {
			return OperationResult.failure(ErrorCode.INVALID_INPUT, "Invalid request.");
		}

		Report found = repo.findById(req.getReportId());
		if (found == null) {
			return OperationResult.failure(ErrorCode.REPORT_NOT_FOUND, "Report not found.");
		}

		try {
			InfoUnit unit = unitFactory.createText(req.getTitle(), req.getTags(), req.getText());
			found.addInfoUnit(unit);
			repo.update(found);
			return OperationResult.success("Text added.");
		} catch (IllegalArgumentException e) {
			return OperationResult.failure(ErrorCode.INVALID_INFO_UNIT_DATA, e.getMessage());
		} catch (ReportNotFoundException e) {
			return OperationResult.failure(ErrorCode.REPORT_NOT_FOUND, "Report not found.");
		}
	}

	public OperationResult addImageInfoUnit(AddImageInfoUnitRequest req) {
		if (req == null || req.getReportId() == null || req.getReportId().isBlank()) {
			return OperationResult.failure(ErrorCode.INVALID_INPUT, "Invalid request.");
		}

		Report found = repo.findById(req.getReportId());
		if (found == null) {
			return OperationResult.failure(ErrorCode.REPORT_NOT_FOUND, "Report not found.");
		}

		try {
			InfoUnit unit = unitFactory.createImage(req.getTitle(), req.getTags(), req.getImagePath(), req.getCaption());
			found.addInfoUnit(unit);
			repo.update(found);
			return OperationResult.success("Image added.");
		} catch (IllegalArgumentException e) {
			return OperationResult.failure(ErrorCode.INVALID_INFO_UNIT_DATA, e.getMessage());
		} catch (ReportNotFoundException e) {
			return OperationResult.failure(ErrorCode.REPORT_NOT_FOUND, "Report not found.");
		}
	}

	public OperationResult addTableInfoUnit(AddTableInfoUnitRequest req) {
		if (req == null || req.getReportId() == null || req.getReportId().isBlank()) {
			return OperationResult.failure(ErrorCode.INVALID_INPUT, "Invalid request.");
		}

		Report found = repo.findById(req.getReportId());
		if (found == null) {
			return OperationResult.failure(ErrorCode.REPORT_NOT_FOUND, "Report not found.");
		}

		try {
			InfoUnit unit = unitFactory.createTable(req.getTitle(), req.getTags(), req.getTableData());
			found.addInfoUnit(unit);
			repo.update(found);
			return OperationResult.success("Table added.");
		} catch (IllegalArgumentException e) {
			return OperationResult.failure(ErrorCode.INVALID_INFO_UNIT_DATA, e.getMessage());
		} catch (ReportNotFoundException e) {
			return OperationResult.failure(ErrorCode.REPORT_NOT_FOUND, "Report not found.");
		}
	}

	public OperationResult removeInfoUnit(RemoveInfoUnitRequest req) {
		if (req == null || req.getReportId() == null || req.getReportId().isBlank()
				|| req.getInfoUnitId() == null || req.getInfoUnitId().isBlank()) {
			return OperationResult.failure(ErrorCode.INVALID_INPUT, "Invalid request.");
		}

		Report found = repo.findById(req.getReportId());
		if (found == null) {
			return OperationResult.failure(ErrorCode.REPORT_NOT_FOUND, "Report not found.");
		}

		boolean ok = found.removeInfoUnit(req.getInfoUnitId());
		if (!ok) {
			return OperationResult.failure(ErrorCode.INFO_UNIT_NOT_FOUND, "InfoUnit not found.");
		}

		try {
			repo.update(found);
			return OperationResult.success("InfoUnit removed.");
		} catch (ReportNotFoundException e) {
			return OperationResult.failure(ErrorCode.REPORT_NOT_FOUND, "Report not found.");
		}
	}

	public ExportResult exportReport(ExportReportRequest req) {
		if (req == null || req.getReportId() == null || req.getReportId().isBlank()
				|| req.getOutputPath() == null || req.getOutputPath().isBlank()) {
			return new ExportResult(false, ErrorCode.INVALID_INPUT, "Invalid export request.", null);
		}

		if (req.getFormat() == null) {
			return new ExportResult(false, ErrorCode.UNSUPPORTED_EXPORT_FORMAT, "Unsupported format.", null);
		}

		Report found = repo.findById(req.getReportId());
		if (found == null) {
			return new ExportResult(false, ErrorCode.REPORT_NOT_FOUND, "Report not found.", null);
		}

		IReportExporter exporter = chooseExporter(req.getFormat());
		if (exporter == null) {
			return new ExportResult(false, ErrorCode.EXPORT_FAILED, "Exporter not available.", null);
		}

		try {
			exporter.export(found, req.getOutputPath());
			return new ExportResult(true, ErrorCode.NONE, "Report exported.", req.getOutputPath());
		} catch (Exception e) {
			return new ExportResult(false, ErrorCode.EXPORT_FAILED, "Export failed.", null);
		}
	}

	public ExportResult exportFilteredReport(ExportFilteredReportRequest req) {
		if (req == null || req.getReportId() == null || req.getReportId().isBlank()
				|| req.getOutputPath() == null || req.getOutputPath().isBlank()) {
			return new ExportResult(false, ErrorCode.INVALID_INPUT, "Invalid export request.", null);
		}

		if (!hasValidTag(req.getTags())) {
			return new ExportResult(false, ErrorCode.INVALID_INPUT, "Filter tags cannot be empty.", null);
		}

		if (req.getFormat() == null) {
			return new ExportResult(false, ErrorCode.UNSUPPORTED_EXPORT_FORMAT, "Unsupported format.", null);
		}

		Report found = repo.findById(req.getReportId());
		if (found == null) {
			return new ExportResult(false, ErrorCode.REPORT_NOT_FOUND, "Report not found.", null);
		}

		IReportExporter exporter = chooseExporter(req.getFormat());
		if (exporter == null) {
			return new ExportResult(false, ErrorCode.EXPORT_FAILED, "Exporter not available.", null);
		}

		// ftiaxnoume proswrino report mono me ta tags xwris na to valoume sto repo
		Report temp = found.filterByTags(req.getTags());

		try {
			exporter.export(temp, req.getOutputPath());
			return new ExportResult(true, ErrorCode.NONE, "Filtered report exported.", req.getOutputPath());
		} catch (Exception e) {
			return new ExportResult(false, ErrorCode.EXPORT_FAILED, "Export failed.", null);
		}
	}

	private IReportExporter chooseExporter(ExportFormat format) {
		if (format == ExportFormat.HTML) {
			return htmlExporter;
		}
		if (format == ExportFormat.POWERPOINT) {
			return pptExporter;
		}
		return null;
	}

	private boolean hasValidTag(List<String> tags) {
		if (tags == null || tags.isEmpty()) {
			return false;
		}
		for (int i = 0; i < tags.size(); i++) {
			String t = tags.get(i);
			if (t != null && !t.isBlank()) {
				return true;
			}
		}
		return false;
	}
}
