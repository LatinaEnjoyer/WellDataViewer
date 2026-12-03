package app.project.welldataviewer.dataset;

import app.project.welldataviewer.curve.CurveTreeDTO;

import java.util.List;

public record DatasetTreeDTO(
        Long id,
        String name,
        List<CurveTreeDTO> curves
) {
}
