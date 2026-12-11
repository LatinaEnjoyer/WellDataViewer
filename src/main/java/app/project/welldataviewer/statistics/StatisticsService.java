package app.project.welldataviewer.statistics;

import app.project.welldataviewer.curve.Curve;
import app.project.welldataviewer.curve.CurveRepository;
import app.project.welldataviewer.exception.ResourceNotFoundException;


import app.project.welldataviewer.curve.Curve;
import app.project.welldataviewer.curve.CurveRepository;
import app.project.welldataviewer.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
public class StatisticsService {

    private final CurveRepository curveRepository;

    public StatisticsService(CurveRepository curveRepository) {
        this.curveRepository = curveRepository;
    }

    // Finds the curve and calculates statistics for its values
    public StatisticsDto getStatistics(Long curveId) {
        Curve curve = curveRepository.findById(curveId)
                .orElseThrow(() -> new ResourceNotFoundException("Curve " + curveId + " not found"));
        return calculate(curve.getCurveValues());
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
}