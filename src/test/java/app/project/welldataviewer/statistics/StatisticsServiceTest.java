package app.project.welldataviewer.statistics;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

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

    @Test
    void calculateRegression_fitsKnownPointsWithResiduals() {
        RegressionDto result = statisticsService.calculateRegression(
                List.of(1.0, 2.0, 3.0), List.of(2.0, 1.0, 6.0));

        assertEquals(3, result.count());
        assertEquals(2.0, result.slope(), 1e-9);
        assertEquals(-1.0, result.intercept(), 1e-9);
        assertEquals(4.0 / 7.0, result.rSquared(), 1e-9);
    }

    @Test
    void calculateRegression_skipsIncompletePairsAndFitsPerfectLine() {
        RegressionDto result = statisticsService.calculateRegression(
                Arrays.asList(1.0, null, 2.0, 99.0, 3.0),
                Arrays.asList(5.0, 99.0, 3.0, null, 1.0));

        assertEquals(3, result.count());
        assertEquals(-2.0, result.slope(), 1e-9);
        assertEquals(7.0, result.intercept(), 1e-9);
        assertEquals(1.0, result.rSquared(), 1e-9);
    }

    @Test
    void calculateRegression_returnsUndefinedFitForOnePair() {
        RegressionDto result = statisticsService.calculateRegression(List.of(1.0), List.of(2.0));

        assertEquals(new RegressionDto(1, null, null, null), result);
    }

    @Test
    void calculateRegression_returnsUndefinedFitForConstantX() {
        RegressionDto result = statisticsService.calculateRegression(
                List.of(1.0, 1.0, 1.0), List.of(2.0, 3.0, 4.0));

        assertEquals(new RegressionDto(3, null, null, null), result);
    }

    @Test
    void calculateRegression_returnsUndefinedRSquaredForConstantY() {
        RegressionDto result = statisticsService.calculateRegression(
                List.of(1.0, 2.0, 3.0), List.of(4.0, 4.0, 4.0));

        assertEquals(3, result.count());
        assertEquals(0.0, result.slope(), 1e-9);
        assertEquals(4.0, result.intercept(), 1e-9);
        assertNull(result.rSquared());
    }

    @Test
    void calculateRegression_rejectsListsOfDifferentLengths() {
        assertThrows(IllegalArgumentException.class, () -> statisticsService.calculateRegression(
                List.of(1.0, 2.0), List.of(3.0)));
    }
}
