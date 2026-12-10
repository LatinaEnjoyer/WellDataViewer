package app.project.welldataviewer.statistics;

import app.project.welldataviewer.curve.Curve;
import app.project.welldataviewer.curve.CurveRepository;
import app.project.welldataviewer.dataset.Dataset;
import app.project.welldataviewer.dataset.DepthRange;
import app.project.welldataviewer.dataset.DepthRangeResolver;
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
}