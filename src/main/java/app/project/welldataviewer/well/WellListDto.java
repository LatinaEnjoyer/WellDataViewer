package app.project.welldataviewer.well;

// Only the fields the list needs – no curves or zones
public record WellListDto(Long id, String name, String field) {}
