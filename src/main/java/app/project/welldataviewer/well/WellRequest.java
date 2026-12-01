package app.project.welldataviewer.well;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;


record WellRequest(
        @NotBlank
        String name,

        @Size(max=100)
        String field,


        LocalDate createdAt
) {
}
