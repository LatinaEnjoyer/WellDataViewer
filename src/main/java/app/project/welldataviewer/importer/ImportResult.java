package app.project.welldataviewer.importer;

import java.util.List;

public record ImportResult(Long datasetId,
                           int curveCount,
                           int sampleCount,
                           List<String> warnings) {
}
