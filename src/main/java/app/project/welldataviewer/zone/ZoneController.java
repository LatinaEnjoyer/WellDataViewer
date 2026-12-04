package app.project.welldataviewer.zone;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/wells/{wellId}/zones")
class ZoneController {

    private final ZoneService zoneService;

    ZoneController(ZoneService zoneService) {
        this.zoneService = zoneService;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    List<ZoneResponse> importZones(@PathVariable Long wellId,
                                   @RequestParam("file") MultipartFile file) throws IOException {
        return zoneService.importZonesFromCsv(wellId, file.getInputStream()).stream()
                .map(ZoneResponse::from)
                .toList();
    }

    @GetMapping
    List<ZoneResponse> getZones(@PathVariable Long wellId) {
        return zoneService.getZonesForWell(wellId).stream()
                .map(ZoneResponse::from)
                .toList();
    }
}