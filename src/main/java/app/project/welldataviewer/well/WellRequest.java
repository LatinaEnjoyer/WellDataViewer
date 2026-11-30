package app.project.welldataviewer.well;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;

record WellRequest(
        @NotBlank
        String name,
        String uwi,
        LocalDateTime createdAt,
        String country,
        String location
) {
}
