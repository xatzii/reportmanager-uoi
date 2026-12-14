package gr.uoi.cse.reporter.storage;

import gr.uoi.cse.reporter.model.InfoUnit;
import gr.uoi.cse.reporter.model.Report;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class InMemoryReportRepository implements IReportRepository {
	private Map<String, Report> reports = new LinkedHashMap<>();
	
	public void add(Report report) {
		requireReport(report);
		if (reports.containsKey(report.getId())) {
			throw new DuplicateReportException(report.getId());
		}
		reports.put(report.getId(), copyOf(report));
	}


	public void update(Report report) {
		requireReport(report);
		
		if(!reports.containsKey(report.getId())) {
			throw new ReportNotFoundException(report.getId());
		}
		reports.put(report.getId(), copyOf(report));
	}

	public Report findById(String reportId) {
		if (isBlank(reportId)) {
			return null;
		}
		Report stored = reports.get(reportId);
		if (stored == null) {
			return null;
		}
		return copyOf(stored);
	}

	public List<Report> findAll() {
		List<Report> result = new ArrayList<>();
		for (Report stored : reports.values()) {
			result.add(copyOf(stored));
		}
		return result;
	}


	public List<Report> findByName(String name) {
		if(name == null || name.isBlank()) {
			return new ArrayList<>();
		}
	
		String target = name.trim();
		List<Report> result = new ArrayList<>();
		for (Report stored : reports.values()) {
			if (stored.getName().trim().equalsIgnoreCase(target)) {
				result.add(copyOf(stored));
			}
		}
		return result;
	}
	
	public boolean existsById(String reportId) {
		if (reportId == null || reportId.isBlank()) {
			return false;
		}
		return reports.containsKey(reportId);
	}

	public boolean deleteById(String reportId) {
		if (isBlank(reportId)) {
			return false;
		}
		return reports.remove(reportId) != null;
	}

	public int count() {
		return reports.size();
	}

	private static void requireReport(Report report) {
		if (report == null) {
			throw new IllegalArgumentException("Report cannot be null.");
		}
		
	}

	private static boolean isBlank(String value) {
		return value == null || value.isBlank();
	}
	
	private static Report copyOf(Report source) {
		Report copy = new Report(source.getId(), source.getName());
		for (InfoUnit unit : source.getInfoUnits()) {
			copy.addInfoUnit(unit);
		}
		return copy;
	}
}
