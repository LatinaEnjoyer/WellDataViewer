package app.project.welldataviewer.well;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class WellService {

    private final WellRepository wellRepository;

    public WellService(WellRepository wellRepository) {
        this.wellRepository = wellRepository;
    }

    public List<WellListDto> findAllWells() {
        return wellRepository.findAllForList();
    }
}