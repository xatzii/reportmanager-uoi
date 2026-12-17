package gr.uoi.cse.reporter.export;

import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.time.format.DateTimeFormatter;
import java.util.List;

import javax.imageio.ImageIO;

import org.apache.poi.sl.usermodel.PictureData.PictureType;
import org.apache.poi.sl.usermodel.Placeholder;
import org.apache.poi.xslf.usermodel.XMLSlideShow;
import org.apache.poi.xslf.usermodel.XSLFNotes;
import org.apache.poi.xslf.usermodel.XSLFPictureData;
import org.apache.poi.xslf.usermodel.XSLFPictureShape;
import org.apache.poi.xslf.usermodel.XSLFSlide;
import org.apache.poi.xslf.usermodel.XSLFTable;
import org.apache.poi.xslf.usermodel.XSLFTableCell;
import org.apache.poi.xslf.usermodel.XSLFTableRow;
import org.apache.poi.xslf.usermodel.XSLFTextBox;
import org.apache.poi.xslf.usermodel.XSLFTextShape;

import gr.uoi.cse.reporter.model.ImageInfoUnit;
import gr.uoi.cse.reporter.model.InfoUnit;
import gr.uoi.cse.reporter.model.Report;
import gr.uoi.cse.reporter.model.TableInfoUnit;
import gr.uoi.cse.reporter.model.TextInfoUnit;
import gr.uoi.cse.reporter.model.TitleInfoUnit;

public class PowerPointReportExporter implements IReportExporter {

	private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

	public void export(Report report, String outputPath) throws IOException {
		if (report == null) {
			throw new IllegalArgumentException("Report must not be null.");
		}
		if (outputPath == null || outputPath.isBlank()) {
			throw new IllegalArgumentException("Output path cannot be blank.");
		}

		// elegxos na mhn mas dwsoun fakelo anti gia arxeio .pptx
		File pptFile = new File(outputPath.trim()).getAbsoluteFile();
		if (pptFile.exists() && pptFile.isDirectory()) {
			throw new IOException("Output path cannot be a directory.");
		}

		File outputFolder = pptFile.getParentFile();
		if (outputFolder != null && !outputFolder.exists()) {
			boolean created = outputFolder.mkdirs();
			if (!created && !outputFolder.exists()) {
				throw new IOException("Could not create output folder.");
			}
		}

		try (XMLSlideShow presentation = new XMLSlideShow()) {
			// 1h diafaneia ekswfyllo me to onoma tou report
			addReportCoverSlide(presentation, report.getName());

			List<InfoUnit> units = report.getInfoUnits();
			for (int i = 0; i < units.size(); i++) {
				InfoUnit unit = units.get(i);
				if (unit instanceof TitleInfoUnit) {
					addTitleUnitSlide(presentation, (TitleInfoUnit) unit);
				} else if (unit instanceof TextInfoUnit) {
					addTextUnitSlide(presentation, (TextInfoUnit) unit);
				} else if (unit instanceof ImageInfoUnit) {
					addImageUnitSlide(presentation, (ImageInfoUnit) unit);
				} else if (unit instanceof TableInfoUnit) {
					addTableUnitSlide(presentation, (TableInfoUnit) unit);
				}
			}

			// grafoume to arxeio ston disko mono afou ftiaxtoun oles oi diafaneies swsta
			try (FileOutputStream out = new FileOutputStream(pptFile)) {
				presentation.write(out);
			}
		}
	}

	private static void addReportCoverSlide(XMLSlideShow presentation, String reportName) {
		XSLFSlide slide = presentation.createSlide();
		XSLFTextBox box = slide.createTextBox();
		box.setAnchor(new Rectangle(60, 180, 600, 140));
		box.setText(reportName);
		setFontSizeSafe(box, 28.0);
	}

	private static void addTitleUnitSlide(XMLSlideShow presentation, TitleInfoUnit unit) {
		XSLFSlide slide = presentation.createSlide();
		XSLFTextBox box = slide.createTextBox();
		box.setAnchor(new Rectangle(60, 190, 600, 120));
		box.setText(unit.getTitle());
		setFontSizeSafe(box, 26.0);

		addMetadataToNotes(presentation, slide, unit);
	}

	private static void addTextUnitSlide(XMLSlideShow presentation, TextInfoUnit unit) {
		XSLFSlide slide = presentation.createSlide();
		addSlideHeader(slide, unit.getTitle());

		XSLFTextBox textBox = slide.createTextBox();
		textBox.setAnchor(new Rectangle(60, 120, 600, 280));
		textBox.setText(unit.getText());
		setFontSizeSafe(textBox, 18.0);

		addMetadataToNotes(presentation, slide, unit);
	}

	private static void addTableUnitSlide(XMLSlideShow presentation, TableInfoUnit unit) {
		XSLFSlide slide = presentation.createSlide();
		addSlideHeader(slide, unit.getTitle());

		String[][] values = unit.toArray();
		XSLFTable table = slide.createTable();
		table.setAnchor(new Rectangle(80, 120, 560, 260));
		for (int rowIndex = 0; rowIndex < values.length; rowIndex++) {
			XSLFTableRow row = table.addRow();
			row.setHeight(28.0);

			for (int colIndex = 0; colIndex < values[rowIndex].length; colIndex++) {
				XSLFTableCell cell = row.addCell();
				String cellValue = values[rowIndex][colIndex];
				if (cellValue == null) {
					cellValue = "";
				}
				cell.setText(cellValue);
			}
		}

		addMetadataToNotes(presentation, slide, unit);
	}

	private static void addImageUnitSlide(XMLSlideShow presentation, ImageInfoUnit unit) throws IOException {
		// elegxoume oti yparxei to arxeio eikonas, den einai 0 bytes kai diavazetai kanonika san eikona
		File imageFile = new File(unit.getImagePath().trim());
		if (!imageFile.exists() || !imageFile.isFile() || imageFile.length() == 0) {
			throw new IOException("Invalid or missing image file: " + unit.getImagePath());
		}

		PictureType picType = findPictureType(unit.getImagePath());
		BufferedImage decoded = ImageIO.read(imageFile);
		if (decoded == null) {
			throw new IOException("Corrupted or invalid image file: " + unit.getImagePath());
		}
		byte[] imageBytes = Files.readAllBytes(imageFile.toPath());

		XSLFSlide slide = presentation.createSlide();
		addSlideHeader(slide, unit.getTitle());

		XSLFPictureData pictureData = presentation.addPicture(imageBytes, picType);
		XSLFPictureShape picture = slide.createPicture(pictureData);
		picture.setAnchor(new Rectangle(100, 95, 520, 290));

		if (unit.getCaption() != null && !unit.getCaption().isBlank()) {
			XSLFTextBox captionBox = slide.createTextBox();
			captionBox.setAnchor(new Rectangle(100, 395, 520, 50));
			captionBox.setText(unit.getCaption());
			setFontSizeSafe(captionBox, 14.0);
		}

		addMetadataToNotes(presentation, slide, unit);
	}

	private static void addSlideHeader(XSLFSlide slide, String title) {
		XSLFTextBox titleBox = slide.createTextBox();
		titleBox.setAnchor(new Rectangle(40, 25, 640, 55));
		titleBox.setText(title);
		setFontSizeSafe(titleBox, 24.0);
	}

	private static void setFontSizeSafe(XSLFTextBox box, double size) {
		if (!box.getTextParagraphs().isEmpty()
				&& !box.getTextParagraphs().get(0).getTextRuns().isEmpty()) {
			box.getTextParagraphs().get(0).getTextRuns().get(0).setFontSize(size);
		}
	}

	private static PictureType findPictureType(String path) throws IOException {
		String lower = path.trim().toLowerCase();
		if (lower.endsWith(".png")) {
			return PictureType.PNG;
		}
		if (lower.endsWith(".jpg") || lower.endsWith(".jpeg")) {
			return PictureType.JPEG;
		}
		if (lower.endsWith(".gif")) {
			return PictureType.GIF;
		}
		if (lower.endsWith(".bmp")) {
			return PictureType.BMP;
		}
		throw new IOException("Unsupported image type: " + path);
	}

	private static void addMetadataToNotes(XMLSlideShow presentation, XSLFSlide slide, InfoUnit unit) {
		XSLFNotes notes = presentation.getNotesSlide(slide);
		String metadata = "Creation date: " + unit.getCreationDate().format(DATE_FORMAT)
				+ "\nTags: " + joinTags(unit.getTags());

		for (XSLFTextShape shape : notes.getPlaceholders()) {
			if (shape.getTextType() == Placeholder.BODY) {
				shape.setText(metadata);
				break;
			}
		}
	}

	private static String joinTags(List<String> tags) {
		if (tags == null || tags.isEmpty()) {
			return "-";
		}

		StringBuilder result = new StringBuilder();
		for (int i = 0; i < tags.size(); i++) {
			String tag = tags.get(i);
			if (tag == null || tag.trim().isEmpty()) {
				continue;
			}
			if (result.length() > 0) {
				result.append(", ");
			}
			result.append(tag.trim());
		}

		if (result.length() == 0) {
			return "-";
		}
		return result.toString();
	}
}
