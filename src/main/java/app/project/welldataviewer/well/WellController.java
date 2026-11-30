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
    @ResponseStatus(HttpStatus.ACCEPTED)
    WellResponse createWell(@RequestBody @Valid WellRequest wellWellWell) {
        return wellService.create(wellWellWell);
    }
}
