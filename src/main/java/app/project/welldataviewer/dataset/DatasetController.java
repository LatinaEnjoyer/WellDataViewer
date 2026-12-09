package app.project.welldataviewer.dataset;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class DatasetController {

    private final DatasetService datasetService;

    DatasetController(DatasetService datasetService) {
        this.datasetService = datasetService;
    }

    @DeleteMapping("/datasets/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void deleteDataset(@PathVariable Long id) {
        datasetService.delete(id);
    }
    @GetMapping("/wells/{wellId}/datasets")
    List<DatasetSummaryDTO> getDatasets(@PathVariable Long wellId) {
        return datasetService.findByWell(wellId);
    }

    @GetMapping("/datasets/{id}/curves")
    DatasetCurvesDTO getCurves(@PathVariable Long id,
                               @RequestParam(required = false) Double from,
                               @RequestParam(required = false) Double to,
                               @RequestParam(required = false) Long zoneId) {
        return datasetService.findCurves(id, from, to, zoneId);
    }

}
