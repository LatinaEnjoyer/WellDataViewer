package app.project.welldataviewer.importer;

import app.project.welldataviewer.parser.csv.CsvParser;
import app.project.welldataviewer.parser.csv.CsvRow;
import app.project.welldataviewer.parser.csv.CsvTable;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

@Service
public class CsvPreviewService {

    private static final int PREVIEW_ROW_COUNT = 10;

    public CsvPreview preview(InputStream csv) throws IOException {
        CsvTable table = CsvParser.parse(csv);

        List<List<String>> firstRows = table.rows().stream()
                .limit(PREVIEW_ROW_COUNT)
                .map(CsvRow::getValues)
                .toList();

        return new CsvPreview(table.headers(), table.units(), firstRows, table.rows().size());
    }
}