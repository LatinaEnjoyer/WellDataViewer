package app.project.welldataviewer.well;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/wells")
class WellListController {

    private final WellListService wellListService;

    WellListController(WellListService wellListService) {
        this.wellListService = wellListService;
    }

    @GetMapping
    List<WellListResponse> getWells() {
        return wellListService.findAllWells();
    }


}
