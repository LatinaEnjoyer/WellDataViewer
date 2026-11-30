package skibidi.rizz.welldataviewer.well;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/well")
public class WellController {

    private final WellService wellService;

    public WellController(WellService wellService) {
        this.wellService = wellService;
    }

    @PostMapping("/create")
    @ResponseStatus(HttpStatus.ACCEPTED)
    WellResponse createWell(@RequestBody WellRequest wellWellWell) {
        return wellService.create(wellWellWell);
    }
}
