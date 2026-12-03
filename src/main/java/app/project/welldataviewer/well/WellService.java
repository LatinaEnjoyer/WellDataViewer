package app.project.welldataviewer.well;

import app.project.welldataviewer.dataset.DatasetRepository;
import app.project.welldataviewer.dataset.DatasetService;
import app.project.welldataviewer.exception.ResourceNotFoundException;
import app.project.welldataviewer.zone.ZoneRepository;
import app.project.welldataviewer.zone.ZoneService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class WellService {

    private final WellRepository wellRepository;
    private final DatasetRepository datasetRepository;
    private final ZoneRepository zoneRepository;
    private final DatasetService datasetService;
    private final ZoneService zoneService;

    WellService(WellRepository wellRepository, DatasetRepository datasetRepository, ZoneRepository zoneRepository, DatasetService datasetService, ZoneService zoneService) {
        this.wellRepository = wellRepository;
        this.datasetRepository = datasetRepository;
        this.zoneRepository = zoneRepository;
        this.datasetService = datasetService;
        this.zoneService = zoneService;
    }

    WellResponse create(WellRequest wellRequest) {
        // throws DataIntegrityViolationException if name is not unique.
        Well newWell = new Well(
                wellRequest.name(),
                wellRequest.createdAt()
        );

        return WellMapper.toResponse(wellRepository.save(newWell));
    }

    WellResponse update(Long id, WellUpdateRequest request) {
        Well well = wellRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Well with id " + id + " not found"));

        well.updateMetaData(request.name());

        return WellMapper.toResponse(wellRepository.saveAndFlush(well));
    }
    void delete(Long id) {
        if (!wellRepository.existsById(id)) {
            throw new ResourceNotFoundException("Well with id " + id + " not found");
        }
        datasetService.deleteDatasetsForWell(id);
        zoneService.deleteZonesForWell(id);
        wellRepository.deleteById(id);
    }

    public Well findWell(Long wellId) {
        return wellRepository.findById(wellId)
                .orElseThrow(() -> new ResourceNotFoundException("well " + wellId + " not found"));
    }
}
