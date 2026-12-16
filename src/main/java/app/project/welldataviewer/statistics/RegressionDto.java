package app.project.welldataviewer.statistics;

public record RegressionDto(
        int count,
        Double slope,
        Double intercept,
        Double rSquared
) {
}