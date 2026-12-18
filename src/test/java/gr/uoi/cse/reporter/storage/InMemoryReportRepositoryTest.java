package gr.uoi.cse.reporter.storage;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import gr.uoi.cse.reporter.model.ImageInfoUnit;
import gr.uoi.cse.reporter.model.Report;
import gr.uoi.cse.reporter.model.TableInfoUnit;
import gr.uoi.cse.reporter.model.TextInfoUnit;
import gr.uoi.cse.reporter.model.TitleInfoUnit;

public class InMemoryReportRepositoryTest {

	private IReportRepository repository;

	@BeforeEach
	public void setUp() {
		repository = new InMemoryReportRepository();
	}

	// elenxei oti se teleiws adeio repo kamia methodos den skaei me null h kena
	@Test
	public void testEmptyRepositoryOperationsNeverCrash() {
		assertEquals(0, repository.count());
		assertTrue(repository.findAll().isEmpty());
		assertNull(repository.findById("r-1"));
		assertNull(repository.findById(null));
		assertNull(repository.findById("   "));
		assertTrue(repository.findByName("Climate").isEmpty());
		assertFalse(repository.existsById("r-1"));
		assertFalse(repository.deleteById("r-1"));
	}

	// elegxei oti apothikeuontai swsta kai ta 4 eidh infounits sth seira pou mpikan
	@Test
	public void testAddPreservesAllUnitTypesAndOrder() {
		Report report = new Report("r-1", "Climate");
		TitleInfoUnit u1 = new TitleInfoUnit("u-1", "Intro", Arrays.asList("a"));
		TextInfoUnit u2 = new TextInfoUnit("u-2", "Body", Arrays.asList("b"), "text");
		ImageInfoUnit u3 = new ImageInfoUnit("u-3", "Pic", null, "chart.png", "cap");
		TableInfoUnit u4 = new TableInfoUnit("u-4", "Tab", null, new String[][] { { "H1", "H2" }, { "1", "2" } });

		report.addInfoUnit(u1);
		report.addInfoUnit(u2);
		report.addInfoUnit(u3);
		report.addInfoUnit(u4);
		repository.add(report);

		Report loaded = repository.findById("r-1");
		assertNotNull(loaded);
		assertEquals("r-1", loaded.getId());
		assertEquals("Climate", loaded.getName());
		assertEquals(4, loaded.getInfoUnitCount());
		assertEquals(Arrays.asList(u1, u2, u3, u4), loaded.getInfoUnits());
	}

	// elegxei oti to add(null) kai to diplo id petane ta swsta exceptions xwris na xalasoun to palio report
	@Test
	public void testAddNullAndDuplicateIdThrowAndKeepOriginal() {
		boolean nullErr = false;
		try {
			repository.add(null);
		} catch (IllegalArgumentException e) {
			nullErr = true;
		}
		assertTrue(nullErr);

		Report first = new Report("r-1", "First");
		first.addInfoUnit(new TitleInfoUnit("u-1", "KeepMe", null));
		repository.add(first);

		// idio id me allo onoma -> petaei DuplicateReportException kai krataei to prwto athikto
		String dupId = null;
		try {
			repository.add(new Report("r-1", "Second"));
		} catch (DuplicateReportException ex) {
			dupId = ex.getReportId();
		}
		assertEquals("r-1", dupId);
		assertEquals(1, repository.count());
		assertEquals("First", repository.findById("r-1").getName());
		assertEquals(1, repository.findById("r-1").getInfoUnitCount());
	}

	// elegxei anazhthsh me id kai me onoma (kefalaia/mikra kai kena spaces)
	@Test
	public void testFindByIdAndFindByNameExtremeInputs() {
		repository.add(new Report("r-1", "  Climate  "));
		repository.add(new Report("r-2", "climate"));
		repository.add(new Report("r-3", "Other"));

		// findById me kena, null h spaces gyro apo yparkto id
		assertNull(repository.findById(null));
		assertNull(repository.findById(""));
		assertNull(repository.findById("   "));
		assertNull(repository.findById("  r-1  "));
		assertNull(repository.findById("missing"));

		// findByName agnoei kefalaia/mikra kai kena gyro gyro
		List<Report> found = repository.findByName("  CLIMATE ");
		assertEquals(2, found.size());
		assertEquals("r-1", found.get(0).getId());
		assertEquals("r-2", found.get(1).getId());

		assertTrue(repository.findByName(null).isEmpty());
		assertTrue(repository.findByName("").isEmpty());
		assertTrue(repository.findByName("   ").isEmpty());
		assertTrue(repository.findByName("Clim").isEmpty());
	}

	// elegxei oti to repo krataei antigrafa wste na mhn allazei tipota kryfa xwris update()
	@Test
	public void testDeepCopyIsolationAcrossAddUpdateAndAllFindMethods() {
		Report original = new Report("r-1", "A");
		repository.add(original);

		// 1. allagh sto original META to add den epireazei to repo
		original.addInfoUnit(new TitleInfoUnit("u-1", "Intro", null));
		assertEquals(0, repository.findById("r-1").getInfoUnitCount());

		// 2. allagh sto antikeimeno pou gyrnaei to findById xwris update den epireazei to repo
		Report fromById = repository.findById("r-1");
		fromById.addInfoUnit(new TitleInfoUnit("u-2", "Intro2", null));
		assertEquals(0, repository.findById("r-1").getInfoUnitCount());

		// 3. allagh sto antikeimeno kai sth lista tou findAll() den epireazei to repo
		List<Report> all = repository.findAll();
		all.get(0).addInfoUnit(new TitleInfoUnit("u-3", "Intro3", null));
		all.clear();
		assertEquals(1, repository.count());
		assertEquals(0, repository.findById("r-1").getInfoUnitCount());

		// 4. allagh sto antikeimeno tou findByName() den epireazei to repo
		List<Report> byName = repository.findByName("A");
		byName.get(0).addInfoUnit(new TitleInfoUnit("u-4", "Intro4", null));
		assertEquals(0, repository.findById("r-1").getInfoUnitCount());

		// 5. allagh sto antikeimeno META to update() den mpainei kryfa sto repo
		Report toUpdate = repository.findById("r-1");
		toUpdate.addInfoUnit(new TitleInfoUnit("u-ok", "Saved", null));
		repository.update(toUpdate);
		toUpdate.addInfoUnit(new TitleInfoUnit("u-sneaky", "NotSaved", null));

		assertEquals(1, repository.findById("r-1").getInfoUnitCount());
	}

	// elegxei to update se null/anuparkto report kai oti krataei th seira eisagwghs
	@Test
	public void testUpdateEdgeCasesAndKeepsInsertionOrder() {
		boolean nullErr = false;
		try {
			repository.update(null);
		} catch (IllegalArgumentException e) {
			nullErr = true;
		}
		assertTrue(nullErr);

		String missingId = null;
		try {
			repository.update(new Report("missing-id", "X"));
		} catch (ReportNotFoundException ex) {
			missingId = ex.getReportId();
		}
		assertEquals("missing-id", missingId);
		assertEquals(0, repository.count());

		// to update krataei th thesh tou report sth lista akoma ki an adeiasoume ta units tou
		repository.add(new Report("r-3", "C"));
		repository.add(new Report("r-1", "A"));
		repository.add(new Report("r-2", "B"));

		Report mod = repository.findById("r-1");
		mod.addInfoUnit(new TitleInfoUnit("u-1", "Slide 1", null));
		repository.update(mod);
		assertEquals(1, repository.findById("r-1").getInfoUnitCount());

		mod.removeInfoUnit("u-1");
		repository.update(mod);
		assertEquals(0, repository.findById("r-1").getInfoUnitCount());

		List<Report> ordered = repository.findAll();
		assertEquals("r-3", ordered.get(0).getId());
		assertEquals("r-1", ordered.get(1).getId());
		assertEquals("r-2", ordered.get(2).getId());
	}

	// elegxei existsById, deleteById (kai diplh diagrafh) kai ksana-eisagwgh sto telos
	@Test
	public void testDeleteExistsAndReAddOrderEdgeCases() {
		repository.add(new Report("r-1", "A"));
		repository.add(new Report("r-2", "B"));
		repository.add(new Report("r-3", "C"));

		assertFalse(repository.existsById(null));
		assertFalse(repository.existsById(""));
		assertFalse(repository.existsById("   "));
		assertFalse(repository.existsById("missing"));

		assertFalse(repository.deleteById(null));
		assertFalse(repository.deleteById(""));
		assertFalse(repository.deleteById("   "));
		assertFalse(repository.deleteById("missing"));
		assertEquals(3, repository.count());

		// diagrafoume to mesaio (r-2) -> menoun r-1, r-3 kai 2h diagrafh dinei false
		assertTrue(repository.deleteById("r-2"));
		assertFalse(repository.deleteById("r-2"));
		assertFalse(repository.existsById("r-2"));
		assertNull(repository.findById("r-2"));
		assertTrue(repository.findByName("B").isEmpty());
		assertEquals(2, repository.count());

		// ksana-prosthetoume to r-2 -> mpainei sto telos (r-1, r-3, r-2)
		repository.add(new Report("r-2", "B again"));
		List<Report> all = repository.findAll();
		assertEquals(3, all.size());
		assertEquals("r-1", all.get(0).getId());
		assertEquals("r-3", all.get(1).getId());
		assertEquals("r-2", all.get(2).getId());
		assertEquals("B again", repository.findById("r-2").getName());
	}
}
