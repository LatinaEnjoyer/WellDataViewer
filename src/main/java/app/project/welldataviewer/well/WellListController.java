package app.project.welldataviewer.well;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/wells")
class WellListController {

    private final WellListService wellListService;
    private final WellTreeService wellTreeService;

    WellListController(WellListService wellListService, WellTreeService wellTreeService) {
        this.wellListService = wellListService;
        this.wellTreeService = wellTreeService;
    }

    @GetMapping
    List<WellListResponse> getWells() {
        return wellListService.findAllWells();
    }

    @GetMapping("/tree")
    List<WellTreeDTO> getWellTree() {
        return wellTreeService.findWellTree();
    }
}
