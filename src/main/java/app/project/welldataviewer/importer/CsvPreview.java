package app.project.welldataviewer.importer;

import java.util.List;

// What the frontend needs to let the user choose the depth column
public record CsvPreview(List<String> columns,
                         List<String> units,
                         List<List<String>> rows,
                         int rowCount) {
}