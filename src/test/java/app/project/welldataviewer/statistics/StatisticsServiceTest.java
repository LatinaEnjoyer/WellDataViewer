package app.project.welldataviewer.statistics;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class StatisticsServiceTest {

    private final StatisticsService statisticsService = new StatisticsService(null, null);

    @Test
    void calculate_returnsCorrectStatisticsForKnownNumbers() {
        List<Double> values = List.of(1.0, 2.0, 3.0, 4.0, 5.0);

        StatisticsDto result = statisticsService.calculate(values);

        assertEquals(5, result.count());
        assertEquals(1.0, result.min());
        assertEquals(5.0, result.max());
        assertEquals(3.0, result.mean());
        assertEquals(3.0, result.median());
        assertEquals(Math.sqrt(2.5), result.standardDeviation(), 0.0001);
    }

    @Test
    void calculate_findsMedianForEvenCount() {
        List<Double> values = List.of(4.0, 1.0, 3.0, 2.0);

        StatisticsDto result = statisticsService.calculate(values);

        assertEquals(2.5, result.median());
    }

    @Test
    void calculate_skipsMissingValues() {
        List<Double> values = Arrays.asList(1.0, null, 3.0);

        StatisticsDto result = statisticsService.calculate(values);

        assertEquals(2, result.count());
        assertEquals(2.0, result.mean());
    }

    @Test
    void calculate_returnsZeroStandardDeviationForOneValue() {
        StatisticsDto result = statisticsService.calculate(List.of(7.0));

        assertEquals(1, result.count());
        assertEquals(7.0, result.mean());
        assertEquals(0.0, result.standardDeviation());
    }

    @Test
    void calculate_returnsEmptyStatisticsForEmptyList() {
        StatisticsDto result = statisticsService.calculate(List.of());

        assertEquals(0, result.count());
        assertNull(result.mean());
    }
}