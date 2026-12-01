package app.project.welldataviewer.well;

import java.time.LocalDate;

record WellResponse(
        Long id,
        String name,
        String field,
        LocalDate createdAt
) {
}
