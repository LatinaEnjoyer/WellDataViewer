package app.project.welldataviewer.well;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
class WellController {

    private final WellService wellService;
    private final WellTreeService wellTreeService;

    WellController(WellService wellService, WellTreeService wellTreeService) {
        this.wellService = wellService;
        this.wellTreeService = wellTreeService;
    }

    @GetMapping("/wells")
    List<WellListResponse> getWells() {
        return wellService.findAllWells();
    }

    @GetMapping("/wells/tree")
    List<WellTreeDTO> getWellTree() {
        return wellTreeService.findWellTree();
    }

    @PostMapping("/well/create")
    @ResponseStatus(HttpStatus.CREATED)
    WellResponse createWell(@RequestBody @Valid WellRequest wellRequest) {
        return wellService.create(wellRequest);
    }

    @PutMapping("/well/{id}")
    WellResponse updateWell(@PathVariable Long id, @RequestBody @Valid WellUpdateRequest request) {
        return wellService.update(id, request);
    }
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void deleteWell(@PathVariable Long id) {
        wellService.delete(id);
    }

}
