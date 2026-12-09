package app.project.welldataviewer.dataset;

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
}