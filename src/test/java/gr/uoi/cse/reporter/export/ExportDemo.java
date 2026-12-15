package gr.uoi.cse.reporter.export;

import gr.uoi.cse.reporter.model.ImageInfoUnit;
import gr.uoi.cse.reporter.model.Report;
import gr.uoi.cse.reporter.model.TableInfoUnit;
import gr.uoi.cse.reporter.model.TextInfoUnit;
import gr.uoi.cse.reporter.model.TitleInfoUnit;

import java.util.Arrays;

public class ExportDemo {

    public static void main(String[] args) throws Exception {

        Report report = new Report("demo-1", "Demo report");

        report.addInfoUnit(new TitleInfoUnit("Introduction", Arrays.asList("demo")));
        report.addInfoUnit(new TextInfoUnit("Summary", Arrays.asList("climate", "text"),
                "This text was exported from a Report object."));
        report.addInfoUnit(new TableInfoUnit("Temperatures", Arrays.asList("table"),
                new String[][] {
                        { "Year", "Value" },
                        { "2024", "12.5" },
                        { "2025", "13.7" } }));
        report.addInfoUnit(new ImageInfoUnit("Chart", Arrays.asList("chart"),
                "src/main/resources/sample_input/temperature-chart.png", "Temperature chart"));

        new HtmlReportExporter().export(report, "output/demo.html");
        //new PowerPointReportExporter().export(report, "output/demo.pptx");

        System.out.println("Done. Check the output folder.");
    }
}