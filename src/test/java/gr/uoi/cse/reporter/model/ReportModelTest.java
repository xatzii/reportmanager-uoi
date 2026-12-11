package gr.uoi.cse.reporter.model;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.Test;

public class ReportModelTest {

    @Test
    public void testCreateReportAndAddRemoveInfoUnits() {
        Report report = new Report("r-1", "Climate Report");

        assertEquals("r-1", report.getId());
        assertEquals("Climate Report", report.getName());
        assertEquals(0, report.getInfoUnitCount());

        TitleInfoUnit u1 = new TitleInfoUnit("u-1", "Intro", Arrays.asList("climate", "intro"));
        TextInfoUnit u2 = new TextInfoUnit("u-2", "Summary", Arrays.asList("summary"), "Some text");

        report.addInfoUnit(u1);
        report.addInfoUnit(u2);

        assertEquals(2, report.getInfoUnitCount());
        assertEquals(Arrays.asList(u1, u2), report.getInfoUnits());
        assertTrue(report.findInfoUnitById("u-1").isPresent());

        assertThrows(IllegalArgumentException.class, () -> report.addInfoUnit(u1));

        assertTrue(report.removeInfoUnit("u-1"));
        assertFalse(report.removeInfoUnit("u-1"));
        assertEquals(1, report.getInfoUnitCount());
        assertEquals(Collections.singletonList(u2), report.getInfoUnits());
    }

    @Test
    public void testInfoUnitCreationDateAndTags() {
        LocalDateTime before = LocalDateTime.now().minusSeconds(1);

        List<String> inputTags = new ArrayList<>(Arrays.asList(" climate ", "CLIMATE", "", null, "Temperature"));
        TitleInfoUnit unit = new TitleInfoUnit("u-1", "Heading", inputTags);
        inputTags.add("mutated");

        assertNotNull(unit.getCreationDate());
        assertFalse(unit.getCreationDate().isBefore(before));
        assertEquals(Arrays.asList("climate", "Temperature"), unit.getTags());
        assertTrue(unit.hasTag("climate"));
        assertTrue(unit.hasTag("TEMPERATURE"));
        assertFalse(unit.hasTag("other"));
        assertTrue(unit.hasAnyTag(Arrays.asList("other", "climate")));
        assertThrows(UnsupportedOperationException.class, () -> unit.getTags().add("x"));
    }

    @Test
    public void testFilterByTagsDoesNotModifyOriginal() {
        Report report = new Report("r-1", "Climate Report");
        TitleInfoUnit u1 = new TitleInfoUnit("u-1", "Intro", Arrays.asList("climate"));
        TextInfoUnit u2 = new TextInfoUnit("u-2", "Notes", Arrays.asList("storytelling"), "Body");
        ImageInfoUnit u3 = new ImageInfoUnit("u-3", "Chart", Arrays.asList("temperature", "chart"), "chart.png", "Caption");

        report.addInfoUnit(u1);
        report.addInfoUnit(u2);
        report.addInfoUnit(u3);

        Report filtered = report.filterByTags(Arrays.asList("climate", "temperature"));

        assertNotEquals(report.getId(), filtered.getId());
        assertEquals(report.getName(), filtered.getName());
        assertEquals(Arrays.asList(u1, u3), filtered.getInfoUnits());
        assertEquals(3, report.getInfoUnitCount());

        filtered.removeInfoUnit("u-1");
        assertEquals(1, filtered.getInfoUnitCount());
        assertEquals(3, report.getInfoUnitCount());
    }

    @Test
    public void testTableInfoUnitDefensiveCopiesAndValidation() {
        String[][] data = {
            {"Metric", "Value"},
            {"CO2", "420"},
            {"Temp", "1.2"}
        };

        TableInfoUnit table = new TableInfoUnit("u-4", "Climate Data", Arrays.asList("tables"), data);
        data[0][0] = "CHANGED";
        data[1][0] = "CHANGED";

        assertEquals(InfoUnitType.TABLE, table.getType());
        assertEquals(Arrays.asList("Metric", "Value"), table.getHeaders());
        assertEquals(2, table.getRowCount());
        assertEquals(2, table.getColumnCount());
        assertEquals(Arrays.asList("CO2", "420"), table.getRows().get(0));

        assertThrows(UnsupportedOperationException.class, () -> table.getHeaders().add("Extra"));
        assertThrows(UnsupportedOperationException.class, () -> table.getRows().add(Arrays.asList("a", "b")));
        assertThrows(IllegalArgumentException.class, () ->
                new TableInfoUnit("u-5", "Bad", null, new String[][]{{"A", "B"}, {"only-one"}}));
    }

    @Test
    public void testInvalidInputsThrowException() {
        assertThrows(IllegalArgumentException.class, () -> new Report(" ", "Valid"));
        assertThrows(IllegalArgumentException.class, () -> new Report("r-1", " "));
        assertThrows(IllegalArgumentException.class, () -> new TextInfoUnit("u-1", "Title", null, " "));
        assertThrows(IllegalArgumentException.class, () -> new ImageInfoUnit("u-1", "Title", null, "", "cap"));
    }
}