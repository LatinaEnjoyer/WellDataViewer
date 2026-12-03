package app.project.welldataviewer.zone;

// Det, frontenden får tilbage. Vi sender ikke entityen direkte ud.
record ZoneResponse(Long id, String name, double topDepth, double bottomDepth) {

    static ZoneResponse from(Zone zone) {
        return new ZoneResponse(zone.getId(), zone.getName(), zone.getTopDepth(), zone.getBottomDepth());
    }
}