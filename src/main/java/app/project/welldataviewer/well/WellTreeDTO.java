package app.project.welldataviewer.well;

import app.project.welldataviewer.dataset.DatasetTreeDTO;
import app.project.welldataviewer.zone.ZoneTreeDTO;

import java.util.List;

public record WellTreeDTO(
        Long id,
        String name,
        List<DatasetTreeDTO> datasets,
        List<ZoneTreeDTO> zones
) {
}
