package app.project.welldataviewer.well;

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
                wellRequest.uwi(),
                wellRequest.createdAt(),
                wellRequest.country(),
                wellRequest.location()
        );

        return WellMapper.toResponse(wellRepository.save(newWell));
    }
}
