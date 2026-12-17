package gr.uoi.cse.reporter.service;

import static org.junit.jupiter.api.Assertions.*;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import gr.uoi.cse.reporter.export.IReportExporter;
import gr.uoi.cse.reporter.input.init.ReportManagerFactory;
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
import gr.uoi.cse.reporter.input.result.OperationResult;
import gr.uoi.cse.reporter.input.result.ReportContentsResult;
import gr.uoi.cse.reporter.input.result.ReportListResult;
import gr.uoi.cse.reporter.model.Report;
import gr.uoi.cse.reporter.storage.InMemoryReportRepository;

public class ReporterServiceTest {

	private ReportManager manager;
	private static final String SAMPLE_IMG = "src/main/resources/sample_input/temperature-chart.png";
	private static final String SAMPLE_TSV = "src/main/resources/sample_input/AtmoCO2Monthly.tsv";

	// pseytikos exporter pou petaei panta IOException gia na doume an krassarei to ReportManager
	private static class BrokenExporter implements IReportExporter {
		public void export(Report report, String outputPath) throws IOException {
			throw new IOException("Disk error");
		}
	}

	@BeforeEach
	public void setUp() {
		manager = new ReportManager();
	}

	// voithitikh methodos pou ftiaxnei report kai gyrnaei to id tou
	private String createAndGetId(String name) {
		OperationResult res = manager.createReport(new CreateReportRequest(name));
		assertTrue(res.isSuccessful());
		ReportListResult list = manager.getReports();
		for (int i = 0; i < list.getReports().size(); i++) {
			if (list.getReports().get(i).getName().equals(name.trim())) {
				return list.getReports().get(i).getId();
			}
		}
		return null;
	}

	// elegxei dhmiourgia report me null, kena onomata kai diplo onoma (akoma kai me kefalaia/spaces)
	@Test
	public void testCreateReportExtremeCases() {
		OperationResult r1 = manager.createReport(null);
		assertFalse(r1.isSuccessful());
		assertEquals(ErrorCode.INVALID_INPUT, r1.getErrorCode());

		OperationResult r2 = manager.createReport(new CreateReportRequest(null));
		assertFalse(r2.isSuccessful());
		assertEquals(ErrorCode.INVALID_INPUT, r2.getErrorCode());

		OperationResult r3 = manager.createReport(new CreateReportRequest("   "));
		assertFalse(r3.isSuccessful());
		assertEquals(ErrorCode.INVALID_INPUT, r3.getErrorCode());

		// kanoniko report kai meta idio onoma me kefalaia kai kena gyro gyro
		OperationResult ok = manager.createReport(new CreateReportRequest("Climate Report"));
		assertTrue(ok.isSuccessful());
		assertEquals(ErrorCode.NONE, ok.getErrorCode());

		OperationResult dup = manager.createReport(new CreateReportRequest("  CLIMATE report  "));
		assertFalse(dup.isSuccessful());
		assertEquals(ErrorCode.DUPLICATE_REPORT_NAME, dup.getErrorCode());

		assertEquals(1, manager.getReports().getReports().size());
	}

	// elegxei getReportContents me null request, keno id kai anuparkto reportId
	@Test
	public void testGetReportContentsEdgeCases() {
		ReportContentsResult c1 = manager.getReportContents(null);
		assertFalse(c1.isSuccessful());
		assertEquals(ErrorCode.INVALID_INPUT, c1.getErrorCode());

		ReportContentsResult c2 = manager.getReportContents(new GetReportContentsRequest("  "));
		assertFalse(c2.isSuccessful());
		assertEquals(ErrorCode.INVALID_INPUT, c2.getErrorCode());

		ReportContentsResult c3 = manager.getReportContents(new GetReportContentsRequest("akaroo-id"));
		assertFalse(c3.isSuccessful());
		assertEquals(ErrorCode.REPORT_NOT_FOUND, c3.getErrorCode());
	}

	// elegxei prosthikh kai twn 4 InfoUnits otan to request einai null h to report den yparxei
	@Test
	public void testAddUnitsWithNullRequestOrMissingReport() {
		assertEquals(ErrorCode.INVALID_INPUT, manager.addTitleInfoUnit(null).getErrorCode());
		assertEquals(ErrorCode.INVALID_INPUT, manager.addTextInfoUnit(null).getErrorCode());
		assertEquals(ErrorCode.INVALID_INPUT, manager.addImageInfoUnit(null).getErrorCode());
		assertEquals(ErrorCode.INVALID_INPUT, manager.addTableInfoUnit(null).getErrorCode());

		OperationResult emptyIdRes = manager.addTitleInfoUnit(new AddTitleInfoUnitRequest("", "Title", null));
		assertEquals(ErrorCode.INVALID_INPUT, emptyIdRes.getErrorCode());

		// anuparkto report id kai sta 4 eidh
		OperationResult m1 = manager.addTitleInfoUnit(new AddTitleInfoUnitRequest("missing", "Title", null));
		assertEquals(ErrorCode.REPORT_NOT_FOUND, m1.getErrorCode());

		OperationResult m2 = manager.addTextInfoUnit(new AddTextInfoUnitRequest("missing", "Title", null, "Body"));
		assertEquals(ErrorCode.REPORT_NOT_FOUND, m2.getErrorCode());

		OperationResult m3 = manager.addImageInfoUnit(
				new AddImageInfoUnitRequest("missing", "Title", null, SAMPLE_IMG, "cap"));
		assertEquals(ErrorCode.REPORT_NOT_FOUND, m3.getErrorCode());

		String[][] validTable = { { "A", "B" }, { "1", "2" } };
		OperationResult m4 = manager.addTableInfoUnit(
				new AddTableInfoUnitRequest("missing", "Title", null, validTable));
		assertEquals(ErrorCode.REPORT_NOT_FOUND, m4.getErrorCode());
	}

	// elegxei Title kai Text me kenous titlous/keimena kai vromika tags
	@Test
	public void testAddTitleAndTextExtremeData() {
		String id = createAndGetId("Text Test");

		OperationResult t1 = manager.addTitleInfoUnit(new AddTitleInfoUnitRequest(id, "   ", null));
		assertFalse(t1.isSuccessful());
		assertEquals(ErrorCode.INVALID_INFO_UNIT_DATA, t1.getErrorCode());

		OperationResult tx1 = manager.addTextInfoUnit(new AddTextInfoUnitRequest(id, "Valid", null, "   "));
		assertFalse(tx1.isSuccessful());
		assertEquals(ErrorCode.INVALID_INFO_UNIT_DATA, tx1.getErrorCode());

		OperationResult tx2 = manager.addTextInfoUnit(new AddTextInfoUnitRequest(id, null, null, "Some text"));
		assertFalse(tx2.isSuccessful());
		assertEquals(ErrorCode.INVALID_INFO_UNIT_DATA, tx2.getErrorCode());

		// vromika tags me null, kena kai diplotypa den prepei na skane
		List<String> messyTags = Arrays.asList(" tag1 ", "TAG1", null, "", "   ");
		OperationResult ok = manager.addTextInfoUnit(new AddTextInfoUnitRequest(id, "Intro", messyTags, "Hello"));
		assertTrue(ok.isSuccessful());
		assertEquals(1, manager.getReportContents(new GetReportContentsRequest(id)).getInfoUnits().size());
	}

	// elegxei oles tis pagides eikonas: anuparkth, .tsv, fakelos .png, 0 bytes kai xalasmeno .png!
	@Test
	public void testAddImageExtremeCases() throws IOException {
		String id = createAndGetId("Image Test");

		// keno path kai anuparkto arxeio
		OperationResult im1 = manager.addImageInfoUnit(new AddImageInfoUnitRequest(id, "Img", null, "  ", "cap"));
		assertEquals(ErrorCode.INVALID_INFO_UNIT_DATA, im1.getErrorCode());

		OperationResult im2 = manager.addImageInfoUnit(
				new AddImageInfoUnitRequest(id, "Img", null, "target/no_such_pic.png", "cap"));
		assertEquals(ErrorCode.INVALID_INFO_UNIT_DATA, im2.getErrorCode());

		// yparkto arxeio pou omws DEN einai eikona (.tsv)
		OperationResult im3 = manager.addImageInfoUnit(
				new AddImageInfoUnitRequest(id, "Img", null, SAMPLE_TSV, "cap"));
		assertEquals(ErrorCode.INVALID_INFO_UNIT_DATA, im3.getErrorCode());

		// fakelos pou exei onoma .png anti gia kanoniko arxeio
		File fakeDir = new File("target/test-temp/fakeDir.png");
		fakeDir.mkdirs();
		OperationResult im4 = manager.addImageInfoUnit(
				new AddImageInfoUnitRequest(id, "Img", null, fakeDir.getPath(), "cap"));
		assertEquals(ErrorCode.INVALID_INFO_UNIT_DATA, im4.getErrorCode());
		fakeDir.delete();

		// adeio arxeio 0 bytes me katalhksh .png
		File emptyImg = new File("target/test-temp/empty.png");
		emptyImg.getParentFile().mkdirs();
		if (emptyImg.exists()) {
			emptyImg.delete();
		}
		emptyImg.createNewFile();
		OperationResult im5 = manager.addImageInfoUnit(
				new AddImageInfoUnitRequest(id, "Img", null, emptyImg.getPath(), "cap"));
		assertEquals(ErrorCode.INVALID_INFO_UNIT_DATA, im5.getErrorCode());
		emptyImg.delete();

		// katestrammeno arxeio .png pou exei mesa aplo keimeno anti gia eikona!
		File brokenImg = new File("target/test-temp/corrupted.png");
		Files.writeString(brokenImg.toPath(), "this is not real png bytes");
		OperationResult im6 = manager.addImageInfoUnit(
				new AddImageInfoUnitRequest(id, "Img", null, brokenImg.getPath(), "cap"));
		assertEquals(ErrorCode.INVALID_INFO_UNIT_DATA, im6.getErrorCode());
		brokenImg.delete();

		// kanonikh eikona me kena sto path kai null caption prepei na douleuei
		OperationResult ok = manager.addImageInfoUnit(
				new AddImageInfoUnitRequest(id, "Valid Chart", null, "  " + SAMPLE_IMG + "  ", null));
		assertTrue(ok.isSuccessful());
	}

	// elegxei olous tous lathos pinakes (null, adeios, kenh epikefalida, asynepeis sthles)
	@Test
	public void testAddTableExtremeCases() {
		String id = createAndGetId("Table Test");

		OperationResult tb1 = manager.addTableInfoUnit(new AddTableInfoUnitRequest(id, "T", null, null));
		assertEquals(ErrorCode.INVALID_INFO_UNIT_DATA, tb1.getErrorCode());

		OperationResult tb2 = manager.addTableInfoUnit(new AddTableInfoUnitRequest(id, "T", null, new String[0][0]));
		assertEquals(ErrorCode.INVALID_INFO_UNIT_DATA, tb2.getErrorCode());

		OperationResult tb3 = manager.addTableInfoUnit(
				new AddTableInfoUnitRequest(id, "T", null, new String[][] { {} }));
		assertEquals(ErrorCode.INVALID_INFO_UNIT_DATA, tb3.getErrorCode());

		// kenh epikefalida sthlhs
		String[][] blankHeader = { { "Col1", "   " }, { "1", "2" } };
		OperationResult tb4 = manager.addTableInfoUnit(new AddTableInfoUnitRequest(id, "T", null, blankHeader));
		assertEquals(ErrorCode.INVALID_INFO_UNIT_DATA, tb4.getErrorCode());

		// null grammh dedomenwn
		String[][] nullRow = { { "Col1", "Col2" }, null };
		OperationResult tb5 = manager.addTableInfoUnit(new AddTableInfoUnitRequest(id, "T", null, nullRow));
		assertEquals(ErrorCode.INVALID_INFO_UNIT_DATA, tb5.getErrorCode());

		// asynephs pinakas: 2 sthles sthn arxh, 1 sthlh sth 2h grammh
		String[][] badCols = { { "Col1", "Col2" }, { "OnlyOne" } };
		OperationResult tb6 = manager.addTableInfoUnit(new AddTableInfoUnitRequest(id, "T", null, badCols));
		assertEquals(ErrorCode.INVALID_INFO_UNIT_DATA, tb6.getErrorCode());

		// kanenas lathos pinakas den prepei na mphke sto report
		assertEquals(0, manager.getReportContents(new GetReportContentsRequest(id)).getInfoUnits().size());
	}

	// elegxei diagrafh InfoUnit (anuparkto report, anuparkto unit kai diplh diagrafh)
	@Test
	public void testRemoveInfoUnitEdgeCases() {
		String id = createAndGetId("Remove Test");
		manager.addTitleInfoUnit(new AddTitleInfoUnitRequest(id, "First", null));
		String unitId = manager.getReportContents(new GetReportContentsRequest(id)).getInfoUnits().get(0).getId();

		assertEquals(ErrorCode.INVALID_INPUT, manager.removeInfoUnit(null).getErrorCode());
		assertEquals(ErrorCode.INVALID_INPUT,
				manager.removeInfoUnit(new RemoveInfoUnitRequest(id, " ")).getErrorCode());
		assertEquals(ErrorCode.REPORT_NOT_FOUND,
				manager.removeInfoUnit(new RemoveInfoUnitRequest("wrong", unitId)).getErrorCode());
		assertEquals(ErrorCode.INFO_UNIT_NOT_FOUND,
				manager.removeInfoUnit(new RemoveInfoUnitRequest(id, "wrong-unit")).getErrorCode());

		// 1h diagrafh petyxainei, 2h fora gia to idio unit dinei INFO_UNIT_NOT_FOUND
		OperationResult firstTry = manager.removeInfoUnit(new RemoveInfoUnitRequest(id, unitId));
		assertTrue(firstTry.isSuccessful());

		OperationResult secondTry = manager.removeInfoUnit(new RemoveInfoUnitRequest(id, unitId));
		assertFalse(secondTry.isSuccessful());
		assertEquals(ErrorCode.INFO_UNIT_NOT_FOUND, secondTry.getErrorCode());
	}

	// elegxei apotyxies sto export (lathos format, kena tags filtrou kai sfalma diskou IOException)
	@Test
	public void testExportFailureAndBrokenExporterCases() {
		String id = createAndGetId("Export Fail Test");
		manager.addTitleInfoUnit(new AddTitleInfoUnitRequest(id, "Intro", Arrays.asList("climate")));

		assertEquals(ErrorCode.INVALID_INPUT, manager.exportReport(null).getErrorCode());
		assertEquals(ErrorCode.INVALID_INPUT,
				manager.exportReport(new ExportReportRequest(id, ExportFormat.HTML, "  ")).getErrorCode());
		assertEquals(ErrorCode.UNSUPPORTED_EXPORT_FORMAT,
				manager.exportReport(new ExportReportRequest(id, null, "target/test-temp/out.html")).getErrorCode());
		assertEquals(ErrorCode.REPORT_NOT_FOUND,
				manager.exportReport(new ExportReportRequest("missing", ExportFormat.HTML, "target/test-temp/out.html")).getErrorCode());

		// filtered export me kena/null tags
		ExportResult f1 = manager.exportFilteredReport(
				new ExportFilteredReportRequest(id, ExportFormat.HTML, null, "target/test-temp/out.html"));
		assertEquals(ErrorCode.INVALID_INPUT, f1.getErrorCode());

		ExportResult f2 = manager.exportFilteredReport(new ExportFilteredReportRequest(
				id, ExportFormat.HTML, Collections.emptyList(), "target/test-temp/out.html"));
		assertEquals(ErrorCode.INVALID_INPUT, f2.getErrorCode());

		ExportResult f3 = manager.exportFilteredReport(new ExportFilteredReportRequest(
				id, ExportFormat.HTML, Arrays.asList("  ", null), "target/test-temp/out.html"));
		assertEquals(ErrorCode.INVALID_INPUT, f3.getErrorCode());

		// dokimh otan o exporter petaksei IOException na mhn krasarei alla na dwsei EXPORT_FAILED
		ReportManager brokenManager = new ReportManager(
				new InMemoryReportRepository(), new BrokenExporter(), new BrokenExporter());
		brokenManager.createReport(new CreateReportRequest("R1"));
		String brokenRepId = brokenManager.getReports().getReports().get(0).getId();

		ExportResult failedExp = brokenManager.exportReport(
				new ExportReportRequest(brokenRepId, ExportFormat.HTML, "target/test-temp/fail.html"));
		assertFalse(failedExp.isSuccessful());
		assertEquals(ErrorCode.EXPORT_FAILED, failedExp.getErrorCode());
	}

	// synolikos elegxos apo to Factory: vazei ta 4 eidh kai kanei export HTML & PPTX (oloklhro + me filtro)
	@Test
	public void testFullFlowAndFilteredExportKeepsOriginalIntact() throws IOException {
		IReportManager api = ReportManagerFactory.createReportManager();
		assertNotNull(api);

		assertTrue(api.createReport(new CreateReportRequest("Full Report")).isSuccessful());
		String id = api.getReports().getReports().get(0).getId();

		api.addTitleInfoUnit(new AddTitleInfoUnitRequest(id, "Section 1", Arrays.asList("intro")));
		api.addTextInfoUnit(new AddTextInfoUnitRequest(id, "Key Point", Arrays.asList("climate"), "Warming trend"));
		api.addImageInfoUnit(new AddImageInfoUnitRequest(id, "Chart", Arrays.asList("climate"), SAMPLE_IMG, " Chart "));
		String[][] table = { { "Year", "Temp" }, { "2025", "1.4" } };
		api.addTableInfoUnit(new AddTableInfoUnitRequest(id, "Numbers", Arrays.asList("data"), table));

		String fullHtml = "target/test-temp/full-report.html";
		String filteredHtml = "target/test-temp/filtered-report.html";
		String emptyFilteredHtml = "target/test-temp/empty-filtered.html";
		String fullPpt = "target/test-temp/full-report.pptx";
		String filteredPpt = "target/test-temp/filtered-report.pptx";

		ExportResult exp1 = api.exportReport(new ExportReportRequest(id, ExportFormat.HTML, fullHtml));
		assertTrue(exp1.isSuccessful());
		assertTrue(new File(fullHtml).exists());

		ExportResult expPpt1 = api.exportReport(new ExportReportRequest(id, ExportFormat.POWERPOINT, fullPpt));
		assertTrue(expPpt1.isSuccessful());
		assertTrue(new File(fullPpt).exists());

		ExportResult exp2 = api.exportFilteredReport(
				new ExportFilteredReportRequest(id, ExportFormat.HTML, Arrays.asList("climate"), filteredHtml));
		assertTrue(exp2.isSuccessful());
		File f2 = new File(filteredHtml);
		assertTrue(f2.exists());

		ExportResult expPpt2 = api.exportFilteredReport(
				new ExportFilteredReportRequest(id, ExportFormat.POWERPOINT, Arrays.asList("climate"), filteredPpt));
		assertTrue(expPpt2.isSuccessful());
		assertTrue(new File(filteredPpt).exists());

		// koitame oti sto filtered arxeio mphkan MONO ta 2 me tag climate
		String htmlText = Files.readString(f2.toPath());
		assertTrue(htmlText.contains("Key Point"));
		assertTrue(htmlText.contains("Chart"));
		assertFalse(htmlText.contains("Section 1"));
		assertFalse(htmlText.contains("Numbers"));

		// filtro me tag pou den tairiazei pouthena (0 apotelesmata) den prepei na krasarei
		ExportResult exp3 = api.exportFilteredReport(
				new ExportFilteredReportRequest(id, ExportFormat.HTML, Arrays.asList("ghost-tag"), emptyFilteredHtml));
		assertTrue(exp3.isSuccessful());

		// to arxiko report exei akoma kai ta 4 units kai ta proswrina den mphkan sth lista!
		assertEquals(4, api.getReportContents(new GetReportContentsRequest(id)).getInfoUnits().size());
		assertEquals(1, api.getReports().getReports().size());
	}
}
