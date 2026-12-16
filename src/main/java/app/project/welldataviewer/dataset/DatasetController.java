package app.project.welldataviewer.dataset;

import app.project.welldataviewer.curve.CrossPlotDTO;
import app.project.welldataviewer.curve.CurveService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import app.project.welldataviewer.statistics.RegressionDto;
import app.project.welldataviewer.statistics.StatisticsService;


import java.util.List;

@RestController
@RequestMapping("/api")
public class DatasetController {

    private final DatasetService datasetService;
    private final CurveService curveService;
    private final StatisticsService statisticsService;

    DatasetController(DatasetService datasetService, CurveService curveService , StatisticsService statisticsService) {
        this.datasetService = datasetService;
        this.curveService = curveService;
        this.statisticsService = statisticsService;
    }

    @DeleteMapping("/datasets/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void deleteDataset(@PathVariable Long id) {
        datasetService.delete(id);
    }

    @GetMapping("/wells/{wellId}/datasets")
    List<DatasetSummaryDTO> getDatasets(@PathVariable Long wellId) {
        return datasetService.findByWell(wellId);
    }

    @GetMapping("/datasets/{id}/curves")
    DatasetCurvesDTO getCurves(@PathVariable Long id,
                               @RequestParam(required = false) Double from,
                               @RequestParam(required = false) Double to,
                               @RequestParam(required = false) Long zoneId) {
        return datasetService.findCurves(id, from, to, zoneId);
    }

    @GetMapping("/datasets/{datasetId}/crossplot")
    ResponseEntity<CrossPlotDTO> getCurvesForCrossPlot(@PathVariable Long datasetId,
                                                       @RequestParam Long xCurveId,
                                                       @RequestParam Long yCurveId,
                                                       @RequestParam(required = false) Double from,
                                                       @RequestParam(required = false) Double to,
                                                       @RequestParam(required = false) Long zoneId) {
        DepthRange range = datasetService.resolveRange(datasetId, from, to, zoneId);
        CrossPlotDTO crossPlot = curveService.matchCurvesForCrossPlot(xCurveId, yCurveId, datasetId, range);
        // The points are already cleaned (no null or LAS null value), so the line fits exactly what is plotted
        RegressionDto regression = statisticsService.calculateRegression(crossPlot.xAxis(), crossPlot.yAxis());
        return ResponseEntity.ok(crossPlot.withRegression(regression));

    }
}
