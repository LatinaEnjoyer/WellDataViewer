package app.project.welldataviewer.statistics;

import app.project.welldataviewer.curve.Curve;
import app.project.welldataviewer.curve.CurveRepository;
import app.project.welldataviewer.dataset.Dataset;
import app.project.welldataviewer.dataset.DepthRange;
import app.project.welldataviewer.dataset.DepthRangeResolver;
import app.project.welldataviewer.exception.ResourceNotFoundException;


import app.project.welldataviewer.curve.Curve;
import app.project.welldataviewer.curve.CurveRepository;
import app.project.welldataviewer.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
public class StatisticsService {

    private final CurveRepository curveRepository;
    private final DepthRangeResolver depthRangeResolver;

    public StatisticsService(CurveRepository curveRepository, DepthRangeResolver depthRangeResolver) {
        this.curveRepository = curveRepository;
        this.depthRangeResolver = depthRangeResolver;
    }

    // Finds the curve and calculates statistics for its values.
    // from/to or zoneId limit the values to a depth interval, the same way as the curve data endpoint.
    @Transactional(readOnly = true)
    public StatisticsDto getStatistics(Long curveId, Double from, Double to, Long zoneId) {
        Curve curve = curveRepository.findById(curveId)
                .orElseThrow(() -> new ResourceNotFoundException("Curve " + curveId + " not found"));
        Dataset dataset = curve.getDataset();
        DepthRange range = depthRangeResolver.resolve(dataset, from, to, zoneId);

        if (range.isUnbounded()) {
            return calculate(curve.getCurveValues());
        }
        List<Integer> indexes = range.indexesIn(dataset.getDepths());
        return calculate(DepthRange.pick(curve.getCurveValues(), indexes));
    }

    public StatisticsDto calculate(List<Double> values) {
        // Remove missing values (null)
        List<Double> numbers = new ArrayList<>();
        for (Double value : values) {
            if (value != null) {
                numbers.add(value);
            }
        }

        // Nothing to calculate
        if (numbers.isEmpty()) {
            return new StatisticsDto(0, null, null, null, null, null, null, null);
        }

        Collections.sort(numbers);

        int count = numbers.size();
        double min = numbers.get(0);
        double max = numbers.get(count - 1);

        // Mean
        double sum = 0;
        for (double number : numbers) {
            sum += number;
        }
        double mean = sum / count;

        // Median
        double median;
        if (count % 2 == 1) {
            median = numbers.get(count / 2);
        } else {
            median = (numbers.get(count / 2 - 1) + numbers.get(count / 2)) / 2;
        }

        // Standard deviation (sample, divides by count - 1)
        double standardDeviation = 0;
        if (count > 1) {
            double sumOfSquares = 0;
            for (double number : numbers) {
                sumOfSquares += (number - mean) * (number - mean);
            }
            standardDeviation = Math.sqrt(sumOfSquares / (count - 1));
        }

        double p10 = percentile(numbers, 10);
        double p90 = percentile(numbers, 90);

        return new StatisticsDto(count, min, max, mean, median, standardDeviation, p10, p90);
    }

    // Finds the value that the given percent of the numbers are below.
    // The list must be sorted. If the spot is between two numbers, it takes the value in between.
    private double percentile(List<Double> sorted, double percent) {
        double position = percent / 100 * (sorted.size() - 1);
        int lower = (int) position;
        double fraction = position - lower;

        if (lower + 1 >= sorted.size()) {
            return sorted.get(lower);
        }
        return sorted.get(lower) + fraction * (sorted.get(lower + 1) - sorted.get(lower));
    }


    // Fits the straight line y = slope * x + intercept that lies closest to the points (least squares).
    // x and y belong together pair by pair (same depth). Pairs with a missing value are skipped.
    public RegressionDto calculateRegression(List<Double> xValues,List<Double> yValues) {
        if (xValues.size() != yValues.size()){
            throw new IllegalArgumentException(
                    "x and y must have the same number of values (" +xValues.size() + " and " +  yValues.size() + ")");
        }
        List<double[]> points = new ArrayList<>();
        for (int i = 0; i < xValues.size(); i++) {
            Double x = xValues.get(i);
            Double y = yValues.get(i);
            if (x != null && y != null){
                points.add(new double[]{x, y});
            }
        }

        // A line needs at least two points
        int count = points.size();
        if (count < 2){
            return new RegressionDto(count, null, null, null);
        }
        // Means
        double sumX = 0;
        double sumY = 0;
        for (double[] point : points) {
            sumX += point[0];
            sumY += point[1];
        }
        double meanX = sumX / count;
        double meanY = sumY / count;

        // How much x and y vary, alone and together
        double sxx = 0;
        double syy = 0;
        double sxy = 0;
        for (double[] point : points) {
            double dx = point[0] - meanX;
            double dy = point[1] - meanY;
            sxx += dx * dx;
            syy += dy * dy;
            sxy += dx * dy;
        }
        if (sxx == 0){
            return new RegressionDto(count, null, null, null);
        }

        double slope = sxy / sxx;
        double intercept = meanY - slope * meanX;
        // All y values are the same: R^2 is undefined (0/0)
        Double rSquared = syy == 0 ? null : (sxy * sxy) / (sxx * syy);

        return new RegressionDto( count,slope,intercept,rSquared);
    }
}
