package app.project.welldataviewer.statistics;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
public class StatisticsService {

    // Used to histogram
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
            return new StatisticsDto(0, null, null, null, null, null);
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

        return new StatisticsDto(count, min, max, mean, median, standardDeviation);
    }

    // Used by the crossplot: only depths where both curves have a value
    public CrossplotStatisticsDto calculateCrossplot(List<Double> xValues, List<Double> yValues) {
        List<Double> x = new ArrayList<>();
        List<Double> y = new ArrayList<>();

        for (int i = 0; i < xValues.size(); i++) {
            if (xValues.get(i) != null && yValues.get(i) != null) {
                x.add(xValues.get(i));
                y.add(yValues.get(i));
            }
        }

        return new CrossplotStatisticsDto(calculate(x), calculate(y));
    }
}
