package gr.uoi.cse.reporter.model;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.Test;

public class ReportModelTest {

	// voithitikh methodos gia na dokimazoume lathos pinakes xwris polla idia try catch
	private void checkBadTable(String[][] badData) {
		boolean failed = false;
		try {
			new TableInfoUnit("Bad Table", null, badData);
		} catch (IllegalArgumentException e) {
			failed = true;
		}
		assertTrue(failed);
	}

	// elegxei oti to Report den dexetai kena/null id h onoma kai oti ftiaxnei monadiko id mono tou
	@Test
	public void testReportInvalidConstructorsAndAutoId() {
		boolean err1 = false;
		try {
			new Report(null, "Valid");
		} catch (IllegalArgumentException e) {
			err1 = true;
		}
		assertTrue(err1);

		boolean err2 = false;
		try {
			new Report("   ", "Valid");
		} catch (IllegalArgumentException e) {
			err2 = true;
		}
		assertTrue(err2);

		boolean err3 = false;
		try {
			new Report("r-1", null);
		} catch (IllegalArgumentException e) {
			err3 = true;
		}
		assertTrue(err3);

		boolean err4 = false;
		try {
			new Report("   ");
		} catch (IllegalArgumentException e) {
			err4 = true;
		}
		assertTrue(err4);

		// constructor xwris id ftiaxnei kathe fora kainourgio monadiko id
		Report auto1 = new Report("Auto 1");
		Report auto2 = new Report("Auto 2");
		assertNotNull(auto1.getId());
		assertFalse(auto1.getId().isBlank());
		assertNotEquals(auto1.getId(), auto2.getId());
	}

	// elegxei prosthikh, anazhthsh, diagrafh InfoUnits kai diplo id mesa sto idio Report
	@Test
	public void testReportAddFindRemoveAndDuplicateIdEdgeCases() {
		Report report = new Report("r-1", "Climate Report");
		assertEquals("r-1", report.getId());
		assertEquals("Climate Report", report.getName());
		assertEquals(0, report.getInfoUnitCount());

		// null InfoUnit prepei na petaksei exception
		boolean nullUnitErr = false;
		try {
			report.addInfoUnit(null);
		} catch (IllegalArgumentException e) {
			nullUnitErr = true;
		}
		assertTrue(nullUnitErr);

		TitleInfoUnit u1 = new TitleInfoUnit("u-1", "Intro", Arrays.asList("climate", "intro"));
		TextInfoUnit u2 = new TextInfoUnit("u-2", "Summary", Arrays.asList("summary"), "Some text");
		report.addInfoUnit(u1);
		report.addInfoUnit(u2);

		assertEquals(2, report.getInfoUnitCount());
		assertEquals(Arrays.asList(u1, u2), report.getInfoUnits());
		assertEquals(u1, report.findInfoUnitById("u-1"));
		assertTrue(report.containsInfoUnit("u-1"));

		// akoma kai diaforetiko eidos unit me to IDIO id prepei na aporriptetai
		TextInfoUnit sameIdDifferentType = new TextInfoUnit("u-1", "Other", null, "Other text");
		boolean dupErr = false;
		try {
			report.addInfoUnit(sameIdDifferentType);
		} catch (IllegalArgumentException e) {
			dupErr = true;
		}
		assertTrue(dupErr);
		assertEquals(2, report.getInfoUnitCount());

		// h lista apo to getInfoUnits() einai kleidwmenh gia na mhn thn peirazei kaneis ap eksw
		boolean listLocked = false;
		try {
			report.getInfoUnits().clear();
		} catch (UnsupportedOperationException e) {
			listLocked = true;
		}
		assertTrue(listLocked);
		assertEquals(2, report.getInfoUnitCount());

		// akraia cases se find, contains kai remove me null / kena / anuparkta ids
		assertNull(report.findInfoUnitById(null));
		assertNull(report.findInfoUnitById("   "));
		assertNull(report.findInfoUnitById("missing"));
		assertFalse(report.containsInfoUnit(null));
		assertFalse(report.containsInfoUnit("missing"));
		assertFalse(report.removeInfoUnit((String) null));
		assertFalse(report.removeInfoUnit("   "));
		assertFalse(report.removeInfoUnit((InfoUnit) null));

		// diagrafh thn 1h fora petyxainei, th 2h fora gia to idio dinei false
		assertTrue(report.removeInfoUnit(u1));
		assertFalse(report.removeInfoUnit("u-1"));
		assertEquals(1, report.getInfoUnitCount());
		assertEquals(Arrays.asList(u2), report.getInfoUnits());
	}

	// elegxei aytomato creationDate, katharismo tags apo kena/diplotypa kai equals/hashCode
	@Test
	public void testInfoUnitTypesMetadataTagsAndEquals() {
		LocalDateTime before = LocalDateTime.now().minusSeconds(1);

		List<String> rawTags = new ArrayList<>(Arrays.asList(" climate ", "CLIMATE", "", null, "   ", "Temperature"));
		TitleInfoUnit titleUnit = new TitleInfoUnit("u-1", "Heading", rawTags);
		// peirazoume thn arxikh lista meta gia na doume oti den allazei to InfoUnit
		rawTags.add("extra");

		assertEquals(InfoUnitType.TITLE, titleUnit.getType());
		assertEquals("[TITLE]Heading", titleUnit.getDescription());
		assertNotNull(titleUnit.getCreationDate());
		assertFalse(titleUnit.getCreationDate().isBefore(before));
		assertEquals(Arrays.asList("climate", "Temperature"), titleUnit.getTags());

		// kleidwmenh lista tags
		boolean tagsLocked = false;
		try {
			titleUnit.getTags().add("hack");
		} catch (UnsupportedOperationException e) {
			tagsLocked = true;
		}
		assertTrue(tagsLocked);

		// akraia cases sto hasTag kai hasAnyTag me null, kena kai kefalaia
		assertTrue(titleUnit.hasTag("  CLIMATE  "));
		assertTrue(titleUnit.hasTag("temperature"));
		assertFalse(titleUnit.hasTag(null));
		assertFalse(titleUnit.hasTag("   "));
		assertFalse(titleUnit.hasTag("other"));

		assertFalse(titleUnit.hasAnyTag(null));
		assertFalse(titleUnit.hasAnyTag(Collections.emptyList()));
		assertFalse(titleUnit.hasAnyTag(Arrays.asList(null, "   ")));
		assertTrue(titleUnit.hasAnyTag(Arrays.asList(null, "  ", "TEMPERATURE")));

		// dyo InfoUnits me to idio id thewrountai idia sto equals
		TextInfoUnit sameId = new TextInfoUnit("u-1", "Other", null, "Body");
		assertEquals(titleUnit, sameId);
		assertEquals(titleUnit.hashCode(), sameId.hashCode());
		assertNotEquals(titleUnit, null);
		assertNotEquals(titleUnit, "not-a-unit");
	}

	// elegxei oti Title, Text kai Image petane exception otan leipoun ta ypoxrewtika pedia tous
	@Test
	public void testTitleTextAndImageExtremeValidation() {
		boolean e1 = false;
		try {
			new TitleInfoUnit("  ", "Valid", null);
		} catch (IllegalArgumentException e) {
			e1 = true;
		}
		assertTrue(e1);

		boolean e2 = false;
		try {
			new TitleInfoUnit(null, null);
		} catch (IllegalArgumentException e) {
			e2 = true;
		}
		assertTrue(e2);

		// keno text se TextInfoUnit
		boolean e3 = false;
		try {
			new TextInfoUnit("u-1", "Title", null, "   ");
		} catch (IllegalArgumentException e) {
			e3 = true;
		}
		assertTrue(e3);

		boolean e4 = false;
		try {
			new TextInfoUnit("Title", null, null);
		} catch (IllegalArgumentException e) {
			e4 = true;
		}
		assertTrue(e4);

		// keno imagePath se ImageInfoUnit
		boolean e5 = false;
		try {
			new ImageInfoUnit("u-1", "Title", null, "  ", "cap");
		} catch (IllegalArgumentException e) {
			e5 = true;
		}
		assertTrue(e5);

		boolean e6 = false;
		try {
			new ImageInfoUnit("Title", null, null, "cap");
		} catch (IllegalArgumentException e) {
			e6 = true;
		}
		assertTrue(e6);

		// otan to caption einai null prepei na ginetai "" gia na mhn skaei pouthena
		ImageInfoUnit imgNullCap = new ImageInfoUnit("Chart", null, "pic.png", null);
		assertEquals(InfoUnitType.IMAGE, imgNullCap.getType());
		assertEquals("", imgNullCap.getCaption());
	}

	// elegxei olous tous lathos pinakes kai oti den borei kaneis na xalasei tis times tou pinaka ap eksw
	@Test
	public void testTableInfoUnitExtremeCasesAndDefensiveCopies() {
		// null kai adeioi pinakes
		checkBadTable(null);
		checkBadTable(new String[0][0]);
		checkBadTable(new String[][] { null });
		checkBadTable(new String[][] { {} });

		// null h kenh epikefalida sthlhs
		checkBadTable(new String[][] { { null } });
		checkBadTable(new String[][] { { "Col1", "   " }, { "1", "2" } });

		// null grammh dedomenwn kai grammes me ligoteres h perissoteres sthles
		checkBadTable(new String[][] { { "Col1", "Col2" }, null });
		checkBadTable(new String[][] { { "Col1", "Col2" }, { "OnlyOne" } });
		checkBadTable(new String[][] { { "Col1", "Col2" }, { "1", "2", "3" } });

		// pinakas mono me epikefalides (0 grammes timwn) επιτρεπεται κανονικα
		TableInfoUnit headerOnly = new TableInfoUnit("Headers Only", null, new String[][] { { "A", "B" } });
		assertEquals(0, headerOnly.getRowCount());
		assertEquals(2, headerOnly.getColumnCount());
		assertEquals(1, headerOnly.toArray().length);

		// null keli timhs ginetai "" kai allages ston ekswteriko pinaka den allazoun to TableInfoUnit
		String[][] data = {
				{ "Metric", "Value" },
				{ "CO2", null },
				{ "Temp", "1.2" }
		};
		TableInfoUnit table = new TableInfoUnit("u-4", "Climate Data", Arrays.asList("tables"), data);

		data[0][0] = "HACKED";
		data[1][1] = "HACKED";
		String[][] arr = table.toArray();
		arr[0][0] = "HACKED_AGAIN";

		assertEquals(InfoUnitType.TABLE, table.getType());
		assertEquals(Arrays.asList("Metric", "Value"), table.getHeaders());
		assertEquals("", table.getRows().get(0).get(1));
		assertEquals("Metric", table.toArray()[0][0]);

		// kleidwmenes listes headers kai rows
		boolean hLocked = false;
		try {
			table.getHeaders().add("Extra");
		} catch (UnsupportedOperationException e) {
			hLocked = true;
		}
		assertTrue(hLocked);

		boolean rLocked = false;
		try {
			table.getRows().get(0).set(0, "HackInner");
		} catch (UnsupportedOperationException e) {
			rLocked = true;
		}
		assertTrue(rLocked);
	}

	// elegxei to filtrarisma me tags kai oti to arxiko Report menei panta athikto
	@Test
	public void testFilterByTagsExtremeCasesAndReportEquals() {
		Report report = new Report("r-1", "Climate Report");
		TitleInfoUnit u1 = new TitleInfoUnit("u-1", "Intro", Arrays.asList("climate"));
		TextInfoUnit u2 = new TextInfoUnit("u-2", "Notes", Arrays.asList("storytelling"), "Body");
		ImageInfoUnit u3 = new ImageInfoUnit("u-3", "Chart", Arrays.asList("temperature", "chart"), "chart.png", "Cap");

		report.addInfoUnit(u1);
		report.addInfoUnit(u2);
		report.addInfoUnit(u3);

		// filtro me null h kenh lista tags den krasarei, apla gyrnaei adeio proswrino report
		Report emptyFilter1 = report.filterByTags(null);
		assertEquals(0, emptyFilter1.getInfoUnitCount());

		Report emptyFilter2 = report.filterByTags(Collections.emptyList());
		assertEquals(0, emptyFilter2.getInfoUnitCount());

		// filtro me kefalaia, kena kai null mesa sth lista
		Report filtered = report.filterByTags(Arrays.asList(null, "  ", " CLIMATE ", "TEMPERATURE"));
		assertNotEquals(report.getId(), filtered.getId());
		assertEquals(report.getName(), filtered.getName());
		assertEquals(Arrays.asList(u1, u3), filtered.getInfoUnits());

		// an svhsoume kati apo to filtered, to arxiko exei akoma kai ta 3!
		filtered.removeInfoUnit("u-1");
		assertEquals(1, filtered.getInfoUnitCount());
		assertEquals(3, report.getInfoUnitCount());

		// Report equals & hashCode me vash to id
		Report sameIdReport = new Report("r-1", "Different Name");
		assertEquals(report, sameIdReport);
		assertEquals(report.hashCode(), sameIdReport.hashCode());
		assertNotEquals(report, null);
		assertNotEquals(report, "string");
	}
}
