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
                                                   @RequestParam("type") DatasetType type,
                                                   @RequestParam(value = "depthColumn", required = false) String depthColumn)
            throws IOException {
        String fileName = file.getOriginalFilename();
        try (InputStream in = file.getInputStream()) {
            ImportResult result = isCsv(fileName)
                    ? importService.importCsv(wellId, fileName, in, type, depthColumn)
                    : importService.importFile(wellId, fileName, in, type);
            return ResponseEntity.status(HttpStatus.CREATED).body(result);
        }
    }

    private boolean isCsv(String fileName) {
        return fileName != null && fileName.toLowerCase().endsWith(".csv");
    }
}

