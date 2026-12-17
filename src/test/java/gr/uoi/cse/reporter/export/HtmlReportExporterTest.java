package gr.uoi.cse.reporter.export;

import static org.junit.jupiter.api.Assertions.*;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import gr.uoi.cse.reporter.model.ImageInfoUnit;
import gr.uoi.cse.reporter.model.Report;
import gr.uoi.cse.reporter.model.TableInfoUnit;
import gr.uoi.cse.reporter.model.TextInfoUnit;
import gr.uoi.cse.reporter.model.TitleInfoUnit;

public class HtmlReportExporterTest {

	private HtmlReportExporter exporter;
	private static final String SAMPLE_IMG = "src/main/resources/sample_input/temperature-chart.png";

	@BeforeEach
	public void setUp() {
		exporter = new HtmlReportExporter();
	}

	// elegxei oti null report h keno outputPath petane IllegalArgumentException
	@Test
	public void testNullReportAndBlankOutputPath() throws IOException {
		Report rep = new Report("r-1", "Test Report");

		boolean failed1 = false;
		try {
			exporter.export(null, "target/test-export/a.html");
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

	// elegxei oti an dwsoume yparxonta fakelo anti gia arxeio .html petaei IOException
	@Test
	public void testOutputPathIsDirectoryThrowsIOException() {
		Report rep = new Report("r-1", "Dir Test");
		rep.addInfoUnit(new ImageInfoUnit("Chart", null, SAMPLE_IMG, "cap"));

		File dir = new File("target/test-export/existingFolder");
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

	// elegxei eksagwgh adeiou report (0 diafaneies)
	@Test
	public void testExportEmptyReport() throws IOException {
		Report emptyRep = new Report("r-empty", "Empty Report");
		String outPath = "target/test-export/empty.html";

		exporter.export(emptyRep, outPath);

		File f = new File(outPath);
		assertTrue(f.exists());

		String html = Files.readString(f.toPath());
		assertTrue(html.contains("<h1>Empty Report</h1>"));
		assertFalse(html.contains("<section>"));
	}

	// elegxei eksagwgh me ola ta 4 eidh, seira, metadata kai antigrafh eikonas ston fakelo tou html
	@Test
	public void testExportAllTypesOrderMetadataAndImageCopy() throws IOException {
		Report rep = new Report("r-full", "Climate Full");

		// to 1o xwris tags gia na doume oti grafei "-"
		rep.addInfoUnit(new TitleInfoUnit("First Title", null));
		rep.addInfoUnit(new TextInfoUnit("Second Text", Arrays.asList("climate", "info"), "Body paragraph"));
		String[][] data = { { "Year", "Val" }, { "2025", "14.2" } };
		rep.addInfoUnit(new TableInfoUnit("Third Table", Arrays.asList("table"), data));
		rep.addInfoUnit(new ImageInfoUnit("Fourth Image", Arrays.asList("chart"), SAMPLE_IMG, "My caption"));

		String outPath = "target/test-export/sub-folder/full.html";
		exporter.export(rep, outPath);

		File htmlFile = new File(outPath);
		assertTrue(htmlFile.exists());

		// elenxoume oti antigrafthke kai h eikona ston idio fakelo me to html
		File copiedPic = new File(htmlFile.getParentFile(), "temperature-chart.png");
		assertTrue(copiedPic.exists());
		assertTrue(copiedPic.length() > 0);

		String html = Files.readString(htmlFile.toPath());

		// elegxos oti kleisane swsta ta h2 kai mazi me ta dedomena
		assertTrue(html.contains("<h2>First Title</h2>"));
		assertTrue(html.contains("<h2>Fourth Image</h2>"));
		assertTrue(html.contains("Tags: -"));
		assertTrue(html.contains("Tags: climate, info"));
		assertTrue(html.contains("Created: "));
		assertTrue(html.contains("<th>Year</th>"));
		assertTrue(html.contains("<td>14.2</td>"));
		assertTrue(html.contains("<p>My caption</p>"));

		// elegxos oti krathse akrivws th seira pou mpikan
		int p1 = html.indexOf("First Title");
		int p2 = html.indexOf("Second Text");
		int p3 = html.indexOf("Third Table");
		int p4 = html.indexOf("Fourth Image");
		assertTrue(p1 < p2);
		assertTrue(p2 < p3);
		assertTrue(p3 < p4);
	}

	// elegxei eikona xwris lezanta kai eikona pou einai hdh ston idio fakelo me to html
	@Test
	public void testImageWithBlankCaptionAndAlreadyInOutputFolder() throws IOException {
		File folder = new File("target/test-export/same-folder");
		folder.mkdirs();
		File picInSameFolder = new File(folder, "temperature-chart.png");
		Files.copy(new File(SAMPLE_IMG).toPath(), picInSameFolder.toPath(),
				StandardCopyOption.REPLACE_EXISTING);

		Report rep = new Report("r-img", "Same Folder Test");
		rep.addInfoUnit(new ImageInfoUnit("No Caption Pic", null, picInSameFolder.getPath(), "   "));

		String outPath = new File(folder, "same.html").getPath();
		exporter.export(rep, "  " + outPath + "  ");

		File outFile = new File(outPath);
		assertTrue(outFile.exists());
		assertTrue(picInSameFolder.exists());
		assertTrue(picInSameFolder.length() > 0);

		String html = Files.readString(outFile.toPath());
		assertFalse(html.contains("<p>"));
	}

	// elegxei anuparkth h katestrammenh eikona -> prepei na petaksei IOException
	@Test
	public void testMissingOrCorruptedImageThrowsIOException() throws IOException {
		Report rep = new Report("r-bad-img", "Missing Pic");
		rep.addInfoUnit(new ImageInfoUnit("Ghost", null, "target/test-export/does-not-exist.png", "cap"));

		boolean threwIo1 = false;
		try {
			exporter.export(rep, "target/test-export/bad1.html");
		} catch (IOException e) {
			threwIo1 = true;
		}
		assertTrue(threwIo1);

		// katestrammeno arxeio .png me aplo keimeno mesa
		File broken = new File("target/test-export/corrupted.png");
		broken.getParentFile().mkdirs();
		Files.writeString(broken.toPath(), "fake broken image data");

		Report rep2 = new Report("r-broken-img", "Corrupted Pic");
		rep2.addInfoUnit(new ImageInfoUnit("Broken", null, broken.getPath(), "cap"));

		boolean threwIo2 = false;
		try {
			exporter.export(rep2, "target/test-export/bad2.html");
		} catch (IOException e) {
			threwIo2 = true;
		}
		assertTrue(threwIo2);
		broken.delete();
	}

	// elegxei eidika symvola HTML (<, >, &, ") gia na mhn xalane ton kwdika ths selidas
	@Test
	public void testHtmlSpecialCharactersAreEscaped() throws IOException {
		Report rep = new Report("r-esc", "Report <1> & \"Test\"");
		rep.addInfoUnit(new TextInfoUnit("Title <script>", Arrays.asList("a&b"), "5 > 3 & 2 < 4"));
		rep.addInfoUnit(new ImageInfoUnit("Pic \"quote\"", null, SAMPLE_IMG, "A & B"));

		String outPath = "target/test-export/escaped.html";
		exporter.export(rep, outPath);

		String html = Files.readString(new File(outPath).toPath());

		assertFalse(html.contains("<script>"));
		assertTrue(html.contains("&lt;script&gt;"));
		assertTrue(html.contains("5 &gt; 3 &amp; 2 &lt; 4"));
		assertTrue(html.contains("alt=\"Pic &quot;quote&quot;\""));
	}
}
