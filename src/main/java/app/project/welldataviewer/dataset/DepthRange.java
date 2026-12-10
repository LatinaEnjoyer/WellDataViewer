package app.project.welldataviewer.dataset;

import java.util.ArrayList;
import java.util.List;

// A depth interval, both ends included. A missing from or to means the interval is open in that direction.
public record DepthRange(Double from, Double to) {

    public DepthRange {
        if (from != null && to != null && from > to) {
            throw new IllegalArgumentException("from (" + from + ") must not be greater than to (" + to + ")");
        }
    }

    // True when no filter is set, so all depths are included
    public boolean isUnbounded() {
        return from == null && to == null;
    }

    public boolean contains(Double depth) {
        if (depth == null) {
            return false;
        }
        if (from != null && depth < from) {
            return false;
        }
        return to == null || depth <= to;
    }

    // The positions of the depths inside the range
    public List<Integer> indexesIn(List<Double> depths) {
        List<Integer> indexes = new ArrayList<>();
        for (int i = 0; i < depths.size(); i++) {
            if (contains(depths.get(i))) {
                indexes.add(i);
            }
        }
        return indexes;
    }

    // Takes the values at the given positions, in the same order.
    // Depths and curve values are parallel lists, so the same positions keep them aligned.
    public static List<Double> pick(List<Double> values, List<Integer> indexes) {
        List<Double> picked = new ArrayList<>(indexes.size());
        for (int index : indexes) {
            picked.add(values.get(index));
        }
        return picked;
    }
}
