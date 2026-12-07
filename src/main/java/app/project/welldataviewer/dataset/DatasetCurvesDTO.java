package app.project.welldataviewer.dataset;

import app.project.welldataviewer.curve.CurveDataDTO;

import java.util.List;

public record DatasetCurvesDTO(Long datasetId, String depthUnit, double nullValue,
                               List<Double> depths, List<CurveDataDTO> curves
) {
}
