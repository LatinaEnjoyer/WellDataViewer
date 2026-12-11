package app.project.welldataviewer.statistics;

public record StatisticsDto(
        int count,
        Double min,
        Double max,
        Double mean,
        Double median,
        Double standardDeviation,
        Double p10,
        Double p90
) {
}