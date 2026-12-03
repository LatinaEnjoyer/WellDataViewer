package app.project.welldataviewer.dataset;

import java.util.List;

public record DatasetTreeDTO(
        Long id,
        String name,
        List<CurveTreeDTO> curves
) {
}
