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

    // GET /api/stats?curveId=5
    @GetMapping("/api/stats")
    StatisticsDto getStatistics(@RequestParam Long curveId) {
        return statisticsService.getStatistics(curveId);
    }
}