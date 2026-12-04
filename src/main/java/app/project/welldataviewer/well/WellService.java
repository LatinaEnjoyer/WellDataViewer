package app.project.welldataviewer.well;

import app.project.welldataviewer.dataset.DatasetRepository;
import app.project.welldataviewer.dataset.DatasetService;
import app.project.welldataviewer.exception.ResourceNotFoundException;
import app.project.welldataviewer.zone.ZoneRepository;
import app.project.welldataviewer.zone.ZoneService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class WellService {

    private final WellRepository wellRepository;
    private final DatasetRepository datasetRepository;
    private final ZoneRepository zoneRepository;
    private final DatasetService datasetService;
    private final ZoneService zoneService;
    private final WellHeaderService wellHeaderService;
    private final WellAttributeService wellAttributeService;

    WellService(WellRepository wellRepository, DatasetRepository datasetRepository, ZoneRepository zoneRepository, DatasetService datasetService, ZoneService zoneService, WellHeaderService wellHeaderService, WellAttributeService wellAttributeService) {
        this.wellRepository = wellRepository;
        this.datasetRepository = datasetRepository;
        this.zoneRepository = zoneRepository;
        this.datasetService = datasetService;
        this.zoneService = zoneService;
        this.wellHeaderService = wellHeaderService;
        this.wellAttributeService = wellAttributeService;


    }

    @Transactional(readOnly = true)
    List<WellListResponse> findAllWells() {
        return wellRepository.findAll().stream()
                .map(well -> new WellListResponse(well.id, well.name))
                .toList();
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

    public Well findWell(Long wellId) {
        return wellRepository.findById(wellId)
                .orElseThrow(() -> new ResourceNotFoundException("well " + wellId + " not found"));
    }

    void delete(Long id) {
        if (!wellRepository.existsById(id)) {
            throw new ResourceNotFoundException("Well with id " + id + " not found");
        }
        // Everything that points to the well must be deleted before the well itself
        datasetService.deleteDatasetsForWell(id);   // also deletes curves and survey points
        wellAttributeService.deleteForWell(id);
        wellHeaderService.deleteForWell(id);
        zoneService.deleteZonesForWell(id);
        wellRepository.deleteById(id);
    }
}
