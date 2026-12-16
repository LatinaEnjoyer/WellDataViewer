package app.project.welldataviewer.zone;

// What the frontend receives. The entity is never sent out directly.
record ZoneResponse(Long id, String name, double topDepth, double bottomDepth, String color) {

    static ZoneResponse from(Zone zone) {
        return new ZoneResponse(zone.getId(), zone.getName(), zone.getTopDepth(), zone.getBottomDepth(), zone.getColor());
    }
}