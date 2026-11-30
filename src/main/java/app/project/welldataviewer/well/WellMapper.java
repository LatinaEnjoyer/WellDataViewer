package app.project.welldataviewer.well;

class WellMapper {
    static WellResponse toResponse(Well well) {
        return new WellResponse(
                well.id,
                well.name,
                well.uwi,
                well.createdAt,
                well.country,
                well.location
        );
    }
}
