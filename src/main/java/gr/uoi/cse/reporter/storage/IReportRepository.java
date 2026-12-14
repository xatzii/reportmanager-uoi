package gr.uoi.cse.reporter.storage;

import gr.uoi.cse.reporter.model.Report;
import java.util.List;

public interface IReportRepository {
	List<Report> findByName(String name);
	List<Report> findAll();
	Report findById(String reportId);
	
	void add(Report report);
	void update(Report report);
	
	boolean existsById(String reportId);
	boolean deleteById(String reportId);
	
	int count();
}
