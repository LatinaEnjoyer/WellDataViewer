package app.project.welldataviewer.well;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
class WellListService {

    private final WellRepository wellRepository;

    WellListService(WellRepository wellRepository) {
        this.wellRepository = wellRepository;
    }

    List<WellListResponse> findAllWells() {
        return wellRepository.findAll().stream()
                .map(well -> new WellListResponse(
                        well.id,
                        well.name,
                        well.field == null ? null : well.field.getName()))
                .toList();
    }
}
