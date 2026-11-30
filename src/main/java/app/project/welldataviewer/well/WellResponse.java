package app.project.welldataviewer.well;

import java.time.LocalDateTime;

record WellResponse(
        Long id,
        String name,
        String uwi,
        LocalDateTime createdAt,
        String country,
        String location
) {
}
