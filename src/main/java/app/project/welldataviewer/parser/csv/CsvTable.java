package app.project.welldataviewer.parser.csv;

import java.util.List;

// The result of parsing a file: column names, optional units and all data lines
public record CsvTable(List<String> headers, List<String> units, List<CsvRow> rows) {

    // Some files (e.g. surveys) have a units line below the header line: Feet,Degree,...
    public boolean hasUnits() {
        return !units.isEmpty();
    }

    // The unit of a column, e.g. unitOf("Measured Depth") -> "Feet". Empty if the file has no units.
    public String unitOf(String column) {
        for (int i = 0; i < headers.size(); i++) {
            if (headers.get(i).equalsIgnoreCase(column)) {
                return hasUnits() ? units.get(i) : "";
            }
        }
        throw new CsvParseException(1, "the file has no column named '" + column + "'");
    }

    // Checks that the file has the expected columns before the rows are processed
    public void requireColumns(String... columns) {
        for (String column : columns) {
            boolean found = headers.stream().anyMatch(h -> h.equalsIgnoreCase(column));
            if (!found) {
                throw new CsvParseException(1, "the file is missing column '" + column
                        + "'. Found columns: " + String.join(", ", headers));
            }
        }
    }
}