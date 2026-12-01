package app.project.welldataviewer.well;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDate;


record WellRequest(
        @NotBlank
        String name,
        String uwi,
        LocalDate createdAt,
        String country,
        String location
) {
}
