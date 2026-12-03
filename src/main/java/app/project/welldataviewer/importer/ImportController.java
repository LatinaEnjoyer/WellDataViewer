package app.project.welldataviewer.importer;

import app.project.welldataviewer.dataset.DatasetType;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;

@RestController
@RequestMapping("/api/wells/{wellId}/datasets")
public class ImportController {

    private final ImportService importService;

    public ImportController(ImportService importService) {
        this.importService = importService;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ImportResult> importFile(@PathVariable Long wellId,
                                                   @RequestParam("file") MultipartFile file,
                                                   @RequestParam("type") DatasetType type) throws IOException {
        try (InputStream in = file.getInputStream()) {
            ImportResult result = importService.importFile(wellId, file.getOriginalFilename(), in, type);
            return ResponseEntity.status(HttpStatus.CREATED).body(result);
        }
    }
}

