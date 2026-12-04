package app.project.welldataviewer.well;

import app.project.welldataviewer.curve.CurveRepository;
import app.project.welldataviewer.curve.CurveTreeDTO;
import app.project.welldataviewer.dataset.Dataset;
import app.project.welldataviewer.dataset.DatasetRepository;
import app.project.welldataviewer.dataset.DatasetTreeDTO;
import app.project.welldataviewer.zone.ZoneRepository;
import app.project.welldataviewer.zone.ZoneTreeDTO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
class WellTreeService {

    private final WellRepository wellRepository;
    private final DatasetRepository datasetRepository;
    private final CurveRepository curveRepository;
    private final ZoneRepository zoneRepository;

    WellTreeService(
            WellRepository wellRepository,
            DatasetRepository datasetRepository,
            CurveRepository curveRepository,
            ZoneRepository zoneRepository
    ) {
        this.wellRepository = wellRepository;
        this.datasetRepository = datasetRepository;
        this.curveRepository = curveRepository;
        this.zoneRepository = zoneRepository;
    }

    @Transactional(readOnly = true)
    public List<WellTreeDTO> findWellTree() {
        return wellRepository.findAll().stream()
                .map(this::toWellTree)
                .toList();
    }

    private WellTreeDTO toWellTree(Well well) {
        List<DatasetTreeDTO> datasets = datasetRepository.findByWell_Id(well.getId())
                .stream()
                .map(this::toDatasetTree)
                .toList();

        List<ZoneTreeDTO> zones = zoneRepository.findByWellId(well.getId())
                .stream()
                .map(zone -> new ZoneTreeDTO(zone.getId(), zone.getName()))
                .toList();

        return new WellTreeDTO(well.getId(), well.getName(), datasets, zones);
    }

    private DatasetTreeDTO toDatasetTree(Dataset dataset) {
        List<CurveTreeDTO> curves = curveRepository.findByDataset_Id(dataset.getId())
                .stream()
                .map(curve -> new CurveTreeDTO(
                        curve.getId(),
                        curve.getMnemonic(),
                        curve.getUnit()
                ))
                .toList();

        return new DatasetTreeDTO(dataset.getId(), dataset.getName(), curves);
    }
}
