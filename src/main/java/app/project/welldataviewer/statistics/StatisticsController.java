package app.project.welldataviewer.statistics;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
class StatisticsController {

    private final StatisticsService statisticsService;

    StatisticsController(StatisticsService statisticsService) {
        this.statisticsService = statisticsService;
    }

    // GET /api/stats?curveId=5, optionally with &from=1200&to=1400 or &zoneId=3
    @GetMapping("/api/stats")
    StatisticsDto getStatistics(@RequestParam Long curveId,
                                @RequestParam(required = false) Double from,
                                @RequestParam(required = false) Double to,
                                @RequestParam(required = false) Long zoneId) {
        return statisticsService.getStatistics(curveId, from, to, zoneId);
    }
}