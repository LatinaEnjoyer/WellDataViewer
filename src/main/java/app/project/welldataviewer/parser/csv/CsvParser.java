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

// Læser CSV-filer i dansk (; og decimalkomma) eller engelsk (, og decimalpunktum) format.
// Første linje skal være kolonnenavne. Anden linje må gerne være enheder (fx Feet,Degree).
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
                .setIgnoreEmptyLines(false) // så linjenumrene passer; tomme linjer springes over nedenfor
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
                int lineNumber = (int) record.getRecordNumber() + 1; // +1 for header-linjen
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

    // Excel og Numbers sætter ofte et usynligt BOM-tegn i starten af filen
    private static void skipBom(BufferedReader reader) throws IOException {
        reader.mark(1);
        if (reader.read() != '\uFEFF') {
            reader.reset();
        }
    }

    // Kigger på header-linjen: indeholder den semikolon, er det dansk format
    private static char detectDelimiter(BufferedReader reader) throws IOException {
        reader.mark(MAX_HEADER_LENGTH);
        String headerLine = reader.readLine();
        reader.reset();
        return headerLine != null && headerLine.contains(";") ? ';' : ',';
    }

    private static boolean isBlankLine(CSVRecord record) {
        return record.size() == 1 && record.get(0).isBlank();
    }

    // En enhedslinje har tekst i cellerne, men ingen tal (fx Feet,Degree,Degree)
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