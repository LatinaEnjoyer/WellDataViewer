package app.project.welldataviewer.curve;

import java.util.List;

public record CurveDataDTO(Long id, String mnemonic, String unit, String description, List<Double> values
) {
}
