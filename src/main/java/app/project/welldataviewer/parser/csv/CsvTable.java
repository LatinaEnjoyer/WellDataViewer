package app.project.welldataviewer.parser.csv;

import java.util.List;

// Resultatet af at parse en fil: kolonnenavne, eventuelle enheder og alle datalinjer
public record CsvTable(List<String> headers, List<String> units, List<CsvRow> rows) {

    // Nogle filer (fx survey) har en enhedslinje under header-linjen: Feet,Degree,...
    public boolean hasUnits() {
        return !units.isEmpty();
    }

    // Enheden for en kolonne, fx unitOf("Measured Depth") -> "Feet". Tom tekst, hvis filen ingen enheder har.
    public String unitOf(String column) {
        for (int i = 0; i < headers.size(); i++) {
            if (headers.get(i).equalsIgnoreCase(column)) {
                return hasUnits() ? units.get(i) : "";
            }
        }
        throw new CsvParseException(1, "the file has no column named '" + column + "'");
    }

    // Tjekker at filen har de kolonner, man forventer, før man går i gang med rækkerne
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