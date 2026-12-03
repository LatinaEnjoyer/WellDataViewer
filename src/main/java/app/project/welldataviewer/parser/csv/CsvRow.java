package app.project.welldataviewer.parser.csv;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;

// Én datalinje fra en CSV-fil. Værdier slås op på kolonnenavn (uden forskel på store/små bogstaver).
public class CsvRow {

    private final int lineNumber;
    private final List<String> values;
    private final Map<String, String> valuesByColumn = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);

    CsvRow(int lineNumber, List<String> headers, List<String> values) {
        this.lineNumber = lineNumber;
        this.values = List.copyOf(values);
        for (int i = 0; i < headers.size(); i++) {
            valuesByColumn.put(headers.get(i), values.get(i));
        }
    }

    public int getLineNumber() {
        return lineNumber;
    }

    // Alle værdier i samme rækkefølge som kolonnerne, fx til preview
    public List<String> getValues() {
        return values;
    }

    public String get(String column) {
        if (!valuesByColumn.containsKey(column)) {
            throw new CsvParseException(lineNumber, "column '" + column + "' does not exist in the file");
        }
        return valuesByColumn.get(column);
    }

    public String getRequired(String column) {
        String value = get(column);
        if (value == null || value.isBlank()) {
            throw new CsvParseException(lineNumber, "missing a value in column '" + column + "'");
        }
        return value;
    }

    // Tom celle giver null (fx manglende måling)
    public Double getDouble(String column) {
        String value = get(column);
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return Double.parseDouble(value.replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new CsvParseException(lineNumber,
                    "'" + value + "' is not a valid number in column '" + column + "'");
        }
    }

    public double getRequiredDouble(String column) {
        Double value = getDouble(column);
        if (value == null) {
            throw new CsvParseException(lineNumber, "missing a value in column '" + column + "'");
        }
        return value;
    }
}