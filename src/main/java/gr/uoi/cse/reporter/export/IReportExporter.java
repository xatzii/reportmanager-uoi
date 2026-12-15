package gr.uoi.cse.reporter.export;

import gr.uoi.cse.reporter.model.Report;
import java.io.IOException;


public interface IReportExporter {
	void export(Report report, String outputPath) throws IOException;
}
