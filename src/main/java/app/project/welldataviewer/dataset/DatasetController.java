package app.project.welldataviewer.dataset;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/datasets")
public class DatasetController {

    private final DatasetService datasetService;

    DatasetController(DatasetService datasetService) {
        this.datasetService = datasetService;
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void deleteDataset(@PathVariable Long id) {
        datasetService.delete(id);
    }

}
