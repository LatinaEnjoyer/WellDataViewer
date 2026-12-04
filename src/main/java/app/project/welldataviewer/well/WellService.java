package app.project.welldataviewer.well;

import app.project.welldataviewer.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class WellService {

    private final WellRepository wellRepository;

    WellService(WellRepository wellRepository) {
        this.wellRepository = wellRepository;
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
}
