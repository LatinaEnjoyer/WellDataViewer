package app.project.welldataviewer.well;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/well")
class WellController {

    private final WellService wellService;

    public WellController(WellService wellService) {
        this.wellService = wellService;
    }

    @PostMapping("/create")
    @ResponseStatus(HttpStatus.CREATED)
    WellResponse createWell(@RequestBody @Valid WellRequest wellWellWell) {
        return wellService.create(wellWellWell);
    }

    @PutMapping("/{id}")
    WellResponse updateWell(@PathVariable Long id, @RequestBody @Valid WellUpdateRequest request) {
        return wellService.update(id, request);

    }
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void deleteWell(@PathVariable Long id) {
        wellService.delete(id);
    }

}

