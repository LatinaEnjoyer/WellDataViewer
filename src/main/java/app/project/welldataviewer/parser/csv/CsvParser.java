package app.project.welldataviewer.parser.csv;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

// Reads CSV files in Danish (; and decimal comma) or English (, and decimal point) format.
// The first line must contain column names. The second line may contain units (e.g. Feet,Degree).
public final class CsvParser {

    private static final int MAX_HEADER_LENGTH = 64 * 1024;

    private CsvParser() {}

    public static CsvTable parse(InputStream input) throws IOException {
        BufferedReader reader = new BufferedReader(new InputStreamReader(input, StandardCharsets.UTF_8));
        skipBom(reader);
        char delimiter = detectDelimiter(reader);

        CSVFormat format = CSVFormat.DEFAULT.builder()
                .setDelimiter(delimiter)
                .setHeader()
                .setSkipHeaderRecord(true)
                .setIgnoreEmptyLines(false) // keeps line numbers correct; blank lines are skipped below
                .setTrim(true)
                .build();

        try (CSVParser parser = format.parse(reader)) {
            List<String> headers = parser.getHeaderNames();
            if (headers.isEmpty()) {
                throw new CsvParseException(1, "the file is empty or missing a header line");
            }

            List<String> units = List.of();
            List<CsvRow> rows = new ArrayList<>();

            for (CSVRecord record : parser) {
                int lineNumber = (int) record.getRecordNumber() + 1; // +1 for the header line
                if (isBlankLine(record)) {
                    continue;
                }
                if (record.size() != headers.size()) {
                    throw new CsvParseException(lineNumber, "expected " + headers.size()
                            + " columns, but found " + record.size());
                }
                if (lineNumber == 2 && isUnitsLine(record)) {
                    units = record.toList();
                    continue;
                }
                rows.add(new CsvRow(lineNumber, headers, record.toList()));
            }
            return new CsvTable(headers, units, rows);
        }
    }

    // Excel and Numbers often put an invisible BOM character at the start of the file
    private static void skipBom(BufferedReader reader) throws IOException {
        reader.mark(1);
        if (reader.read() != '\uFEFF') {
            reader.reset();
        }
    }

    // Looks at the header line: if it contains a semicolon, the file uses Danish format
    private static char detectDelimiter(BufferedReader reader) throws IOException {
        reader.mark(MAX_HEADER_LENGTH);
        String headerLine = reader.readLine();
        reader.reset();
        return headerLine != null && headerLine.contains(";") ? ';' : ',';
    }

    private static boolean isBlankLine(CSVRecord record) {
        return record.size() == 1 && record.get(0).isBlank();
    }

    // A units line has text in its cells but no numbers (e.g. Feet,Degree,Degree)
    private static boolean isUnitsLine(CSVRecord record) {
        boolean hasText = false;
        for (String value : record) {
            if (value.isBlank()) continue;
            if (isNumber(value)) return false;
            hasText = true;
        }
        return hasText;
    }

    private static boolean isNumber(String value) {
        try {
            Double.parseDouble(value.replace(',', '.'));
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }
}