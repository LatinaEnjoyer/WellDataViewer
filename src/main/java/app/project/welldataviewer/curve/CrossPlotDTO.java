package app.project.welldataviewer.curve;

import java.util.List;

public record CrossPlotDTO(String xMnemonic, String xUnit, String yMnemonic, String yUnit, List<Double> xAxis, List<Double> yAxis, List<Double> depths) {
}
