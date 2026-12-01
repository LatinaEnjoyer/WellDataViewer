package app.project.welldataviewer.well;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
class WellListController {

    private final WellListService wellListService;

    WellListController(WellListService wellListService) {
        this.wellListService = wellListService;
    }

    @GetMapping("/api/wells")
    List<WellListResponse> getWells() {
        return wellListService.findAllWells();
    }
}
