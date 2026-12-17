package gr.uoi.cse.reporter.export;

import gr.uoi.cse.reporter.model.ImageInfoUnit;
import gr.uoi.cse.reporter.model.InfoUnit;
import gr.uoi.cse.reporter.model.Report;
import gr.uoi.cse.reporter.model.TableInfoUnit;
import gr.uoi.cse.reporter.model.TextInfoUnit;
import gr.uoi.cse.reporter.model.TitleInfoUnit;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.time.format.DateTimeFormatter;
import java.util.List;

import javax.imageio.ImageIO;




public class HtmlReportExporter implements IReportExporter {
	private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

	public void export(Report report, String outputPath) throws IOException {
		if (report == null) {
			throw new IllegalArgumentException("Report must not be null");
		}
		if(outputPath == null || outputPath.isBlank()) {
			throw new IllegalArgumentException("Output path cannot be blank.");
		}
	
		// kaname trim gia tuxon kena kai elegxo an dwsoun fakelo anti gia arxeio .html na petaksei amesws IOException prin antigrapsei eikones
		File htmlFile = new File(outputPath.trim()).getAbsoluteFile();
		if (htmlFile.exists() && htmlFile.isDirectory()) {
			throw new IOException("Output path cannot be a directory.");
		}

		File outputFolder = htmlFile.getParentFile();
		
		if (outputFolder != null && !outputFolder.exists()) {
			boolean created = outputFolder.mkdirs();
			if (!created && !outputFolder.exists()) {
				throw new IOException("Could not create output folder.");
			}
		}
	
		StringBuilder html = new StringBuilder();
		appendDocumentHeader(html, report.getName());
		
		for(InfoUnit unit : report.getInfoUnits()) {
			if (unit instanceof TitleInfoUnit) {
				appendTitleSection(html, unit);
			}
			else if (unit instanceof TextInfoUnit) {
				appendTextSection(html, (TextInfoUnit) unit);
			}
			else if (unit instanceof ImageInfoUnit) {
				appendImageSection(html, (ImageInfoUnit) unit, outputFolder);
			}
			else if (unit instanceof TableInfoUnit) {
				appendTableSection(html, (TableInfoUnit) unit);
			}
		}
	
		html.append("</body>\n");
		html.append("</html>\n");
		
		try (FileWriter writer = new FileWriter(htmlFile, StandardCharsets.UTF_8)) {
		    writer.write(html.toString());
		}
	}
	
	
	private static void appendDocumentHeader(StringBuilder html, String documentTitle) {
		html.append("<!doctype html>\n");
		html.append("<html>\n");
		html.append("<head>\n");
		html.append("<meta charset=\"utf-8\">\n");
		html.append("<title>").append(escape(documentTitle)).append("</title>\n");

		html.append("<style>\n");
		html.append("body { font-family: Arial, sans-serif; max-width: 900px; margin: 40px auto; }\n");
		html.append("section { margin: 28px 0; }\n");
		html.append("img { max-width: 100%; }\n");
		html.append("table { border-collapse: collapse; }\n");
		html.append("th, td { border: 5px solid #888; padding: 6px 10px; }\n");
		html.append("table.metadata { margin: 6px 0 14px 0; }\n");
		html.append("table.metadata td { font-size: 0.8em; font-style: italic; border: 1px solid #ccc; }\n");
		html.append("</style>\n");

		html.append("</head>\n");
		html.append("<body>\n");
		html.append("<h1>").append(escape(documentTitle)).append("</h1>\n");
	}

	private static void appendTitleSection(StringBuilder html, InfoUnit unit) {
		html.append("<section>\n");
		html.append("<h2>").append(escape(unit.getTitle())).append("</h2>\n");
		appendMetadataInfoBox(html, unit);
		html.append("</section>\n");
	}

	private static void appendTextSection(StringBuilder html, TextInfoUnit unit) {
		html.append("<section>\n");
		html.append("<h2>").append(escape(unit.getTitle())).append("</h2>\n");
		appendMetadataInfoBox(html, unit);
		html.append("<p>").append(escape(unit.getText())).append("</p>\n");
		html.append("</section>\n");
	}

	private static void appendTableSection(StringBuilder html, TableInfoUnit unit) {
		String[][] values = unit.toArray();

		html.append("<section>\n");
		html.append("<h2>").append(escape(unit.getTitle())).append("</h2>\n");
		appendMetadataInfoBox(html, unit);
		html.append("<table>\n");

		for (int rowIndex = 0; rowIndex < values.length; rowIndex++) {
			html.append("<tr>");
			for (int columnIndex = 0; columnIndex < values[rowIndex].length; columnIndex++) {
				if (rowIndex == 0) {
					html.append("<th>").append(escape(values[rowIndex][columnIndex])).append("</th>");
				} else {
					html.append("<td>").append(escape(values[rowIndex][columnIndex])).append("</td>");
				}
			}
			html.append("</tr>\n");
		}

		html.append("</table>\n");
		html.append("</section>\n");
	}
	
	
	
	
	
	
	private static void appendImageSection(StringBuilder html, ImageInfoUnit unit, File outputFolder) throws IOException {
		// koitame prwta an yparxei ontws h eikona ston disko kai an diavazetai kanonika
		File sourceImage = new File(unit.getImagePath().trim());
		if (!sourceImage.exists() || !sourceImage.isFile() || sourceImage.length() == 0) {
			throw new IOException("Image file not found: " + unit.getImagePath());
		}

		BufferedImage decoded = ImageIO.read(sourceImage);
		if (decoded == null) {
			throw new IOException("Corrupted or invalid image file: " + unit.getImagePath());
		}

		File copiedImage = new File(outputFolder, sourceImage.getName());
	
		// an h eikona einai hdh mesa ston idio fakelo me to html (opws kanei o client tou kathighth) den thn ksanakanei copy panw ston eauto ths
		if (!sourceImage.getAbsoluteFile().equals(copiedImage.getAbsoluteFile())) {
			Files.copy(sourceImage.toPath(), copiedImage.toPath(), StandardCopyOption.REPLACE_EXISTING);
		}
		
		html.append("<section>\n");
		
		// edw sto telos eixe meinei </h2\n> anti gia </h2>\n kai to ftiaksame
		html.append("<h2>").append(escape(unit.getTitle())).append("</h2>\n");
		
		appendMetadataInfoBox(html, unit);
	
		html.append("<img src=\"").append(escapeAttribute(copiedImage.getName())).append("\" alt=\"").append(escapeAttribute(unit.getTitle())).append("\">\n");
	
		if(!unit.getCaption().isBlank()) {
			html.append("<p>").append(escape(unit.getCaption())).append("</p>\n");
		}
		
		html.append("</section>\n");
	
	}
	
	private static void appendMetadataInfoBox(StringBuilder html, InfoUnit unit) {
		html.append("<table class =\"metadata\">\n");
		html.append("<tr><td>");
		
		html.append("Created: ").append(escape(unit.getCreationDate().format(DATE_FORMAT)));
		
		html.append(" &nbsp; Tags: ").append(escape(joinTags(unit.getTags())));
		
		html.append("</td></tr>\n");
		html.append("</table>\n");
	}
	
	private static String joinTags(List<String> tags) {
		if (tags == null || tags.isEmpty()) {
			return "-";
		}
	
	StringBuilder result = new StringBuilder();
	
	for (String tag : tags) {
		
		if ( tag == null || tag.trim().isEmpty()) {
			continue;
		}
		
		if (result.length()>0) {
			result.append(", ");
		}
		result.append(tag.trim());
	}

	if (result.length() == 0) {
		return "-";
	}

	return result.toString();
}

	private static String escape(String value) {
	if (value == null) {
		return "";
	}	
	return value.replace("&", "&amp;").replace("<" , "&lt;").replace(">", "&gt;");
	}

	private static String escapeAttribute(String value) {
		return escape(value).replace("\"", "&quot;");
	}

}