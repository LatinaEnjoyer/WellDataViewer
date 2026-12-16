package app.project.welldataviewer.dataset;

public record DatasetSummaryDTO(Long id, String name, DatasetType type, String depthUnit, int sampleCount) {
}
