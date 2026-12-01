package app.project.welldataviewer.well;

import jakarta.validation.constraints.NotBlank;

record WellUpdateRequest(
        @NotBlank
        String name

) {
}
