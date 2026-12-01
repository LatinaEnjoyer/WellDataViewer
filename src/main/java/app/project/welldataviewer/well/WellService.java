package app.project.welldataviewer.well;

import app.project.welldataviewer.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
class WellService {

    private final WellRepository wellRepository;

    WellService(WellRepository wellRepository) {
        this.wellRepository = wellRepository;
    }

    WellResponse create(WellRequest wellRequest) {
        // throws DataIntegrityViolationException if name is not unique.
        Well newWell = new Well(
                wellRequest.name(),
                wellRequest.field(),
                wellRequest.createdAt()
        );

        return WellMapper.toResponse(wellRepository.save(newWell));
    }

    WellResponse update(Long id, WellUpdateRequest request) {
        Well well = wellRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Well with id " + id + " not found"));

        well.updateMetaData(request.name(), request.field());

        return WellMapper.toResponse(wellRepository.saveAndFlush(well));
    }
}
