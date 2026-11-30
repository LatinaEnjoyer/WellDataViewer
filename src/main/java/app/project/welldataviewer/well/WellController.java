package app.project.welldataviewer.well;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/wells")
public class WellController {

    private final WellService wellService;

    public WellController(WellService wellService) {
        this.wellService = wellService;
    }

    // GET /api/wells -> [{ "id": 1, "name": "A-12", "field": "Johan Sverdrup" }, ...]
    @GetMapping
    public List<WellListDto> getWells() {
        return wellService.findAllWells();
    }
}
