package gr.uoi.cse.reporter.model;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class TableInfoUnit extends InfoUnit {
	private List<String> headers;
	private List<List<String>> rows;

	public TableInfoUnit(String id, String title, List<String> tags, List<String> headers, List<List<String>> rows) {
		super(id, title, tags);
		validateHeaders(headers);
		this.headers = copyRow(headers);
		this.rows = copyRows(rows, this.headers.size());
	}
	
	public TableInfoUnit(String title, List<String> tags, List<String> headers, List<List<String>> rows) {
		super(title,tags);
		validateHeaders(headers);
		this.headers = copyRow(headers);
		this.rows = copyRows(rows, this.headers.size());
	}

	private static void validateHeaders(List<String> headers) {
		if (headers == null || headers.isEmpty()) {
			throw new IllegalArgumentException("Table cannot have 0 column header.");
		}
		// elegxos na mhn yparxei null h kenh epikefalida sthlhs
		for (int i = 0; i < headers.size(); i++) {
			String h = headers.get(i);
			if (h == null || h.isBlank()) {
				throw new IllegalArgumentException("Table column header cannot be blank.");
			}
		}
	}

	public TableInfoUnit(String id, String title, List<String> tags, String[][] tableData) {
		this(id, title, tags, extractHeaders(tableData), extractRows(tableData));
	}

	public TableInfoUnit(String title, List<String> tags, String[][] tableData) {
		this(title, tags, extractHeaders(tableData), extractRows(tableData));
	}
	public List<String> getHeaders(){
		return Collections.unmodifiableList(new ArrayList<>(headers));
	}
	public List<List<String>> getRows(){
		List<List<String>> result = new ArrayList<>(rows.size());
		for (List<String> row : rows) {
			result.add(Collections.unmodifiableList(new ArrayList<>(row)));
		}
		return Collections.unmodifiableList(result);
	}
	
	public int getColumnCount() {
		return headers.size();
	}

	public int getRowCount() {
		return rows.size();
	}

	public String[][] toArray() {
		String[][] result = new String[rows.size() + 1][headers.size()];
		for (int col = 0; col<headers.size(); col++) {
			result[0][col] = headers.get(col);
		}
	
		for (int rowIndex = 0; rowIndex < rows.size(); rowIndex++) {
			List<String> row = rows.get(rowIndex);
			for (int col = 0; col< headers.size(); col++) {
				result[rowIndex + 1][col] = row.get(col);
			}
		}
		return result;
	}

	public InfoUnitType getType() {
		return InfoUnitType.TABLE;
	}
	
	public static List<String> extractHeaders(String[][] tableData) {
		if (tableData == null || tableData.length == 0 || tableData[0] == null || tableData[0].length == 0) {
			throw new IllegalArgumentException("Talbe data must contain at least a header row.");
		}
		return Arrays.asList(tableData[0]);
	}
	
	private static List<List<String>> extractRows(String[][] tableData) {
		if (tableData == null || tableData.length == 0 || tableData[0] == null || tableData[0].length == 0) {
			throw new IllegalArgumentException("Table data must contain at least a header row.");
		}
		List<List<String>> dataRows = new ArrayList<>();
		for (int i = 1; i < tableData.length; i++) {
			if (tableData[i] == null) {
				throw new IllegalArgumentException("Table row cannot be null.");
			}
			dataRows.add(Arrays.asList(tableData[i]));
		}
		return dataRows;
	}

	private static List<String> copyRow(List<String> source)  {
		List<String> copied = new ArrayList<>(source.size());
		for (String cell : source) {
			if (cell == null) {
				copied.add("");
			}
			else {
				copied.add(cell);
			}
		}
		return Collections.unmodifiableList(copied);
	}
	
	
	private static List<List<String>> copyRows(List<List<String>> sourceRows, int expectedColumns) {
		List<List<String>> copied = new ArrayList<>();
		if (sourceRows == null) {
			return Collections.unmodifiableList(copied);
		}
		for (List<String> row : sourceRows) {
			if (row == null || row.size() != expectedColumns) {
				throw new IllegalArgumentException("Each table row must match the number of column headers.");
			}
			copied.add(copyRow(row));
		}
		return Collections.unmodifiableList(copied);
	}
}
