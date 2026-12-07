package app.project.welldataviewer.importer;

import app.project.welldataviewer.parser.HeaderItem;
import app.project.welldataviewer.parser.LogParseException;
import app.project.welldataviewer.parser.ParsedLog;
import app.project.welldataviewer.parser.csv.CsvParseException;
import app.project.welldataviewer.parser.csv.CsvRow;
import app.project.welldataviewer.parser.csv.CsvTable;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

// Turns a CSV table into a ParsedLog, so CSV files can use the same import as LAS files.
// The column the user chose as depth is moved to index 0, as the import expects.
@Component
public class CsvLogConverter {

    public ParsedLog toParsedLog(CsvTable table, String depthColumn) {
        if (depthColumn == null || depthColumn.isBlank()) {
            throw new LogParseException("choose which column contains the depth");
        }
        table.requireColumns(depthColumn);
        if (table.rows().isEmpty()) {
            throw new CsvParseException(1, "the file contains no data rows");
        }

        List<String> columns = depthFirst(table.headers(), depthColumn);

        List<HeaderItem> curves = new ArrayList<>();
        for (String column : columns) {
            curves.add(new HeaderItem(column, unitOf(table, column), null, null));
        }

        // values[column][row], the same layout as the LAS parser uses
        double[][] values = new double[columns.size()][table.rows().size()];
        for (int row = 0; row < table.rows().size(); row++) {
            CsvRow csvRow = table.rows().get(row);
            values[0][row] = csvRow.getRequiredDouble(columns.get(0));
            for (int column = 1; column < columns.size(); column++) {
                Double value = csvRow.getDouble(columns.get(column));
                values[column][row] = value == null ? Double.NaN : value;
            }
        }

        return new ParsedLog(List.of(), List.of(), curves, List.of(), null, values);
    }

    // The depth column first, then the rest in their original order
    private List<String> depthFirst(List<String> headers, String depthColumn) {
        List<String> columns = new ArrayList<>();
        List<String> others = new ArrayList<>();
        for (String header : headers) {
            if (header.equalsIgnoreCase(depthColumn)) {
                columns.add(header);
            } else {
                others.add(header);
            }
        }
        columns.addAll(others);
        return columns;
    }

    private String unitOf(CsvTable table, String column) {
        String unit = table.unitOf(column);
        return unit.isBlank() ? null : unit;
    }
}