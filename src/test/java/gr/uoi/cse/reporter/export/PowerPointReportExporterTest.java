package gr.uoi.cse.reporter.export;

import static org.junit.jupiter.api.Assertions.*;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.List;

import org.apache.poi.xslf.usermodel.XMLSlideShow;
import org.apache.poi.xslf.usermodel.XSLFNotes;
import org.apache.poi.xslf.usermodel.XSLFPictureShape;
import org.apache.poi.xslf.usermodel.XSLFShape;
import org.apache.poi.xslf.usermodel.XSLFSlide;
import org.apache.poi.xslf.usermodel.XSLFTable;
import org.apache.poi.xslf.usermodel.XSLFTextShape;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import gr.uoi.cse.reporter.model.ImageInfoUnit;
import gr.uoi.cse.reporter.model.Report;
import gr.uoi.cse.reporter.model.TableInfoUnit;
import gr.uoi.cse.reporter.model.TextInfoUnit;
import gr.uoi.cse.reporter.model.TitleInfoUnit;

public class PowerPointReportExporterTest {

	private PowerPointReportExporter exporter;
	private static final String SAMPLE_IMG = "src/main/resources/sample_input/temperature-chart.png";
	private static final String SAMPLE_TSV = "src/main/resources/sample_input/AtmoCO2Monthly.tsv";

	@BeforeEach
	public void setUp() {
		exporter = new PowerPointReportExporter();
	}

	// voithitikh methodos pou mazeyei ola ta keimena mias diafaneias
	private String readSlideTexts(XSLFSlide slide) {
		StringBuilder sb = new StringBuilder();
		List<XSLFShape> shapes = slide.getShapes();
		for (int i = 0; i < shapes.size(); i++) {
			XSLFShape sh = shapes.get(i);
			if (sh instanceof XSLFTextShape) {
				sb.append(((XSLFTextShape) sh).getText()).append("\n");
			}
		}
		return sb.toString();
	}

	// voithitikh methodos pou diavazei tis shmeiwseis (notes) mias diafaneias
	private String readNotesText(XSLFSlide slide) {
		XSLFNotes notes = slide.getNotes();
		if (notes == null) {
			return "";
		}
		StringBuilder sb = new StringBuilder();
		for (XSLFTextShape sh : notes.getPlaceholders()) {
			if (sh.getText() != null) {
				sb.append(sh.getText()).append("\n");
			}
		}
		return sb.toString();
	}

	// elegxei oti null report h keno outputPath petane IllegalArgumentException
	@Test
	public void testNullReportAndBlankOutputPath() throws IOException {
		Report rep = new Report("r-1", "Test Deck");

		boolean failed1 = false;
		try {
			exporter.export(null, "target/test-ppt/a.pptx");
		} catch (IllegalArgumentException e) {
			failed1 = true;
		}
		assertTrue(failed1);

		boolean failed2 = false;
		try {
			exporter.export(rep, null);
		} catch (IllegalArgumentException e) {
			failed2 = true;
		}
		assertTrue(failed2);

		boolean failed3 = false;
		try {
			exporter.export(rep, "   ");
		} catch (IllegalArgumentException e) {
			failed3 = true;
		}
		assertTrue(failed3);
	}

	// elegxei oti an to outputPath einai fakelos petaei IOException
	@Test
	public void testOutputPathIsExistingDirectoryThrowsIOException() {
		Report rep = new Report("r-dir", "Dir Deck");
		File dir = new File("target/test-ppt/dirAsFile");
		dir.mkdirs();

		boolean threwIo = false;
		try {
			exporter.export(rep, dir.getPath());
		} catch (IOException e) {
			threwIo = true;
		}
		assertTrue(threwIo);
		dir.delete();
	}

	// elegxei oti adeio Report ftiaxnei pptx me 1 diafaneia (to ekswfyllo)
	@Test
	public void testExportEmptyReportCreatesCoverSlide() throws IOException {
		Report emptyRep = new Report("r-empty", "Empty Deck");
		String outPath = "target/test-ppt/empty.pptx";

		exporter.export(emptyRep, outPath);

		File f = new File(outPath);
		assertTrue(f.exists());
		assertTrue(f.length() > 0);

		try (FileInputStream in = new FileInputStream(f);
				XMLSlideShow show = new XMLSlideShow(in)) {
			assertEquals(1, show.getSlides().size());
			String coverText = readSlideTexts(show.getSlides().get(0));
			assertTrue(coverText.contains("Empty Deck"));
		}
	}

	// elegxei ola ta 4 eidh diafaneiwn, kelia pinaka, eikona, lezanta kai notes
	@Test
	public void testExportAllTypesOrderTableImageCaptionAndNotes() throws IOException {
		Report rep = new Report("r-full", "Full Deck");

		rep.addInfoUnit(new TitleInfoUnit("Part 1", null));
		rep.addInfoUnit(new TextInfoUnit("Key Idea", Arrays.asList("climate", "text"), "Important message"));
		String[][] data = { { "Year", "Temp" }, { "2025", "1.4" } };
		rep.addInfoUnit(new TableInfoUnit("Data Table", Arrays.asList("table"), data));
		rep.addInfoUnit(new ImageInfoUnit("Temp Chart", Arrays.asList("chart"), SAMPLE_IMG, "Global warming chart"));

		String outPath = "target/test-ppt/nested/full.pptx";
		exporter.export(rep, "  " + outPath + "  ");

		File pptFile = new File(outPath);
		assertTrue(pptFile.exists());

		try (FileInputStream in = new FileInputStream(pptFile);
				XMLSlideShow show = new XMLSlideShow(in)) {

			// 1 ekswfyllo + 4 InfoUnits = 5 diafaneies sth swsth seira
			List<XSLFSlide> slides = show.getSlides();
			assertEquals(5, slides.size());
			assertEquals(1, show.getPictureData().size());

			// Slide 0: ekswfyllo
			assertTrue(readSlideTexts(slides.get(0)).contains("Full Deck"));

			// Slide 1: TitleInfoUnit xwris tags -> Tags: -
			assertTrue(readSlideTexts(slides.get(1)).contains("Part 1"));
			String notes1 = readNotesText(slides.get(1));
			assertTrue(notes1.contains("Creation date: "));
			assertTrue(notes1.contains("Tags: -"));

			// Slide 2: TextInfoUnit
			String s2 = readSlideTexts(slides.get(2));
			assertTrue(s2.contains("Key Idea"));
			assertTrue(s2.contains("Important message"));
			assertTrue(readNotesText(slides.get(2)).contains("Tags: climate, text"));

			// Slide 3: TableInfoUnit -> elenxoume kai ta kelia tou XSLFTable
			assertTrue(readSlideTexts(slides.get(3)).contains("Data Table"));
			XSLFTable foundTable = null;
			for (XSLFShape sh : slides.get(3).getShapes()) {
				if (sh instanceof XSLFTable) {
					foundTable = (XSLFTable) sh;
				}
			}
			assertNotNull(foundTable);
			assertEquals(2, foundTable.getNumberOfRows());
			assertEquals("Year", foundTable.getCell(0, 0).getText());
			assertEquals("1.4", foundTable.getCell(1, 1).getText());
			assertTrue(readNotesText(slides.get(3)).contains("Tags: table"));

			// Slide 4: ImageInfoUnit -> eikona + lezanta + notes
			String s4 = readSlideTexts(slides.get(4));
			assertTrue(s4.contains("Temp Chart"));
			assertTrue(s4.contains("Global warming chart"));
			boolean hasPicShape = false;
			for (XSLFShape sh : slides.get(4).getShapes()) {
				if (sh instanceof XSLFPictureShape) {
					hasPicShape = true;
				}
			}
			assertTrue(hasPicShape);
			assertTrue(readNotesText(slides.get(4)).contains("Tags: chart"));
		}
	}

	// elegxei oti otan h lezanta einai kenh den mpainei 2o adeio kouti keimenou
	@Test
	public void testImageWithBlankCaptionAddsNoCaptionBox() throws IOException {
		Report rep = new Report("r-nocap", "No Caption Deck");
		rep.addInfoUnit(new ImageInfoUnit("Only Title Pic", null, SAMPLE_IMG, "   "));

		String outPath = "target/test-ppt/nocap.pptx";
		exporter.export(rep, outPath);

		try (FileInputStream in = new FileInputStream(outPath);
				XMLSlideShow show = new XMLSlideShow(in)) {
			XSLFSlide imgSlide = show.getSlides().get(1);
			int textBoxes = 0;
			for (XSLFShape sh : imgSlide.getShapes()) {
				if (sh instanceof XSLFTextShape) {
					textBoxes++;
				}
			}
			assertEquals(1, textBoxes);
		}
	}

	// elegxei oles tis xalasmenes eikones (anuparkth, fakelos, 0 bytes, .tsv, katestrammeno .png)
	@Test
	public void testInvalidImageCasesThrowIOExceptionAndLeaveNoBrokenFile() throws IOException {
		// 1. anuparkth eikona -> den afhnei miso-grammeno arxeio pptx ston disko
		Report r1 = new Report("r-bad1", "Bad 1");
		r1.addInfoUnit(new ImageInfoUnit("Missing", null, "target/test-ppt/no-pic.png", "cap"));
		File badOut = new File("target/test-ppt/should-not-exist.pptx");
		if (badOut.exists()) {
			badOut.delete();
		}

		boolean err1 = false;
		try {
			exporter.export(r1, badOut.getPath());
		} catch (IOException e) {
			err1 = true;
		}
		assertTrue(err1);
		assertFalse(badOut.exists());

		// 2. fakelos me onoma .png
		File fakeDir = new File("target/test-ppt/folder.png");
		fakeDir.mkdirs();
		Report r2 = new Report("r-bad2", "Bad 2");
		r2.addInfoUnit(new ImageInfoUnit("DirPic", null, fakeDir.getPath(), "cap"));
		boolean err2 = false;
		try {
			exporter.export(r2, "target/test-ppt/bad2.pptx");
		} catch (IOException e) {
			err2 = true;
		}
		assertTrue(err2);
		fakeDir.delete();

		// 3. adeio arxeio 0 bytes
		File emptyPic = new File("target/test-ppt/zero.png");
		emptyPic.getParentFile().mkdirs();
		emptyPic.createNewFile();
		Report r3 = new Report("r-bad3", "Bad 3");
		r3.addInfoUnit(new ImageInfoUnit("ZeroPic", null, emptyPic.getPath(), "cap"));
		boolean err3 = false;
		try {
			exporter.export(r3, "target/test-ppt/bad3.pptx");
		} catch (IOException e) {
			err3 = true;
		}
		assertTrue(err3);
		emptyPic.delete();

		// 4. arxeio pou den einai eikona (.tsv)
		Report r4 = new Report("r-bad4", "Bad 4");
		r4.addInfoUnit(new ImageInfoUnit("TsvPic", null, SAMPLE_TSV, "cap"));
		boolean err4 = false;
		try {
			exporter.export(r4, "target/test-ppt/bad4.pptx");
		} catch (IOException e) {
			err4 = true;
		}
		assertTrue(err4);

		// 5. katestrammeno arxeio .png pou exei mesa aplo keimeno anti gia eikona!
		File brokenPic = new File("target/test-ppt/corrupted.png");
		Files.writeString(brokenPic.toPath(), "corrupted fake png content");
		Report r5 = new Report("r-bad5", "Bad 5");
		r5.addInfoUnit(new ImageInfoUnit("CorruptPic", null, brokenPic.getPath(), "cap"));
		boolean err5 = false;
		try {
			exporter.export(r5, "target/test-ppt/bad5.pptx");
		} catch (IOException e) {
			err5 = true;
		}
		assertTrue(err5);
		brokenPic.delete();
	}
}
