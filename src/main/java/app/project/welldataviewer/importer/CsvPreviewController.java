package app.project.welldataviewer.importer;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;

@RestController
@RequestMapping("/api/csv-previews")
class CsvPreviewController {

    private final CsvPreviewService csvPreviewService;

    CsvPreviewController(CsvPreviewService csvPreviewService) {
        this.csvPreviewService = csvPreviewService;
    }

    // POST because the file is sent in the request body. Nothing is saved.
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    CsvPreview createPreview(@RequestParam("file") MultipartFile file) throws IOException {
        try (InputStream in = file.getInputStream()) {
            return csvPreviewService.preview(in);
        }
    }
}