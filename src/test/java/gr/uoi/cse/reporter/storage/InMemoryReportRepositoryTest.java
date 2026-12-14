package gr.uoi.cse.reporter.storage;

import static org.junit.jupiter.api.Assertions.*;

import gr.uoi.cse.reporter.model.Report;
import gr.uoi.cse.reporter.model.TextInfoUnit;
import gr.uoi.cse.reporter.model.TitleInfoUnit;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class InMemoryReportRepositoryTest {

    private IReportRepository repository;

    @BeforeEach
    public void setUp() {
        repository = new InMemoryReportRepository();
    }

    @Test
    public void newRepositoryIsEmpty() {
        assertEquals(0, repository.count());
        assertTrue(repository.findAll().isEmpty());
    }

    @Test
    public void addAndFindById() {
        Report report = new Report("r-1", "Climate");
        repository.add(report);

        Report found = repository.findById("r-1");
        assertNotNull(found);
        assertEquals("r-1", found.getId());
        assertEquals("Climate", found.getName());
        assertEquals(1, repository.count());
        assertTrue(repository.existsById("r-1"));
    }

    @Test
    public void addPreservesInfoUnitsAndOrder() {
        Report report = new Report("r-1", "Climate");
        TitleInfoUnit u1 = new TitleInfoUnit("u-1", "Intro", null);
        TextInfoUnit u2 = new TextInfoUnit("u-2", "Body", null, "text");
        report.addInfoUnit(u1);
        report.addInfoUnit(u2);
        repository.add(report);

        Report loaded = repository.findById("r-1");
        assertEquals(2, loaded.getInfoUnitCount());
        assertEquals(u1, loaded.getInfoUnits().get(0));
        assertEquals(u2, loaded.getInfoUnits().get(1));
    }

    @Test
    public void addNullThrows() {
        assertThrows(IllegalArgumentException.class, () -> repository.add(null));
    }

    @Test
    public void addDuplicateIdThrowsAndKeepsOriginal() {
        repository.add(new Report("r-1", "First"));
        DuplicateReportException ex = assertThrows(DuplicateReportException.class,
                () -> repository.add(new Report("r-1", "Second")));
        assertEquals("r-1", ex.getReportId());
        assertEquals(1, repository.count());
        assertEquals("First", repository.findById("r-1").getName());
    }

    @Test
    public void findByIdWithNullBlankOrUnknownIdReturnsNull() {
        repository.add(new Report("r-1", "Climate"));
        assertNull(repository.findById(null));
        assertNull(repository.findById(""));
        assertNull(repository.findById("   "));
        assertNull(repository.findById("missing"));
    }

    @Test
    public void findAllReturnsInsertionOrder() {
        repository.add(new Report("r-3", "C"));
        repository.add(new Report("r-1", "A"));
        repository.add(new Report("r-2", "B"));

        assertEquals(3, repository.findAll().size());
        assertEquals("r-3", repository.findAll().get(0).getId());
        assertEquals("r-1", repository.findAll().get(1).getId());
        assertEquals("r-2", repository.findAll().get(2).getId());
    }

    @Test
    public void findAllReturnsASnapshotNotTheInternalCollection() {
        repository.add(new Report("r-1", "A"));
        var all = repository.findAll();

        all.clear();
        assertEquals(1, repository.count());
        assertEquals(1, repository.findAll().size());

        repository.add(new Report("r-2", "B"));
        assertEquals(0, all.size());
        assertEquals(2, repository.findAll().size());
    }

    @Test
    public void findByNameIgnoresCaseAndWhitespace() {
        repository.add(new Report("r-1", "Climate"));
        repository.add(new Report("r-2", "climate"));
        repository.add(new Report("r-3", "Other"));

        var found = repository.findByName("  CLIMATE ");
        assertEquals(2, found.size());
        assertEquals("r-1", found.get(0).getId());
        assertEquals("r-2", found.get(1).getId());
    }

    @Test
    public void findByNameEdgeCases() {
        repository.add(new Report("r-1", "Climate"));
        assertTrue(repository.findByName(null).isEmpty());
        assertTrue(repository.findByName(" ").isEmpty());
        assertTrue(repository.findByName("Clim").isEmpty());
    }

    @Test
    public void updateReplacesStoredStateAndKeepsPosition() {
        repository.add(new Report("r-1", "A"));
        repository.add(new Report("r-2", "B"));

        Report modified = repository.findById("r-1");
        modified.addInfoUnit(new TitleInfoUnit("u-1", "Intro", null));
        repository.update(modified);

        assertEquals(1, repository.findById("r-1").getInfoUnitCount());
        assertEquals(2, repository.count());
        assertEquals("r-1", repository.findAll().get(0).getId());
    }

    @Test
    public void updateCanChangeName() {
        repository.add(new Report("r-1", "Old"));
        repository.update(new Report("r-1", "New"));
        assertEquals("New", repository.findById("r-1").getName());
        assertTrue(repository.findByName("Old").isEmpty());
    }

    @Test
    public void updateMissingOrNullThrows() {
        assertThrows(IllegalArgumentException.class, () -> repository.update(null));
        ReportNotFoundException ex = assertThrows(ReportNotFoundException.class,
                () -> repository.update(new Report("missing", "X")));
        assertEquals("missing", ex.getReportId());
        assertEquals(0, repository.count());
    }

    @Test
    public void modifyingReportAfterAddDoesNotAffectStoredCopy() {
        Report original = new Report("r-1", "A");
        repository.add(original);
        original.addInfoUnit(new TitleInfoUnit("u-1", "Intro", null));

        assertEquals(0, repository.findById("r-1").getInfoUnitCount());
    }

    @Test
    public void modifyingReturnedReportDoesNotAffectStoredCopy() {
        repository.add(new Report("r-1", "A"));
        Report loaded = repository.findById("r-1");
        loaded.addInfoUnit(new TitleInfoUnit("u-1", "Intro", null));

        assertEquals(0, repository.findById("r-1").getInfoUnitCount());
        assertEquals(0, repository.findAll().get(0).getInfoUnitCount());
    }

    @Test
    public void deleteByIdRemovesReport() {
        repository.add(new Report("r-1", "A"));
        repository.add(new Report("r-2", "B"));

        assertTrue(repository.deleteById("r-1"));
        assertFalse(repository.existsById("r-1"));
        assertNull(repository.findById("r-1"));
        assertEquals(1, repository.count());
        assertFalse(repository.deleteById("r-1"));
    }

    @Test
    public void deleteByIdEdgeCases() {
        repository.add(new Report("r-1", "A"));
        assertFalse(repository.deleteById(null));
        assertFalse(repository.deleteById(" "));
        assertFalse(repository.deleteById("missing"));
        assertEquals(1, repository.count());
    }

    @Test
    public void canReAddAfterDelete() {
        repository.add(new Report("r-1", "A"));
        repository.deleteById("r-1");
        repository.add(new Report("r-1", "A again"));
        assertEquals("A again", repository.findById("r-1").getName());
    }

    @Test
    public void existsByIdEdgeCases() {
        assertFalse(repository.existsById(null));
        assertFalse(repository.existsById(""));
        assertFalse(repository.existsById("missing"));
    }
}