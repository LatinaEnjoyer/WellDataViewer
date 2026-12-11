package app.project.welldataviewer.curve;

import app.project.welldataviewer.statistics.RegressionDto;

import java.util.List;

public record CrossPlotDTO(String xMnemonic, String xUnit, String yMnemonic, String yUnit, List<Double> xAxis, List<Double> yAxis, List<Double> depths, RegressionDto regression) {

    public CrossPlotDTO(String xMnemonic, String xUnit, String yMnemonic, String yUnit, List<Double> xAxis, List<Double> yAxis, List<Double> depths) {

        this(xMnemonic, xUnit, yMnemonic, yUnit, xAxis, yAxis, depths, null);
    }

    public CrossPlotDTO withRegression(RegressionDto regression) {
        return new CrossPlotDTO(xMnemonic, xUnit, yMnemonic, yUnit, xAxis, yAxis, depths, regression);
    }
}

