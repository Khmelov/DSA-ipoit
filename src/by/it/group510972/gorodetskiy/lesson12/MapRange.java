package by.it.group510972.gorodetskiy.lesson12;

import java.util.Comparator;
import java.util.NavigableMap;

final class MapRange implements NavigableOperations {
    private final Tree tree;
    private final Integer low, high;
    private final boolean includeLow, includeHigh, reverse;

    MapRange(Tree tree, Integer low, boolean includeLow, Integer high, boolean includeHigh, boolean reverse) {
        this.tree = tree;
        this.low = low;
        this.high = high;
        this.includeLow = includeLow;
        this.includeHigh = includeHigh;
        this.reverse = reverse;
    }

    public Tree tree() { return tree; }
    public boolean descending() { return reverse; }
    public Comparator<? super Integer> comparator() { return reverse ? Comparator.reverseOrder() : null; }

    private boolean below(int key) { return low != null && (key < low || (key == low && !includeLow)); }
    private boolean above(int key) { return high != null && (key > high || (key == high && !includeHigh)); }
    public boolean permits(int key) { return !below(key) && !above(key); }

    public Integer endpoint(boolean first) {
        boolean up = first != reverse;
        Integer key = tree.neighbor(up ? low : high, up, up ? includeLow : includeHigh);
        return key != null && permits(key) ? key : null;
    }

    public Integer boundedNeighbor(int key, boolean up, boolean inclusive) {
        if (up && below(key)) return endpoint(!reverse);
        if (!up && above(key)) return endpoint(reverse);
        Integer next = tree.neighbor(key, up, inclusive);
        return next != null && permits(next) ? next : null;
    }

    public Integer nextKey(int key) { return higherKey(key); }

    public int size() {
        if (low == null && high == null) return tree.size;
        int count = 0;
        for (Integer key = endpoint(true); key != null; key = nextKey(key)) count++;
        return count;
    }

    public void clear() {
        var iterator = entrySet().iterator();
        while (iterator.hasNext()) {
            iterator.next();
            iterator.remove();
        }
    }

    private void checkEndpoint(Integer key, boolean inclusive) {
        if (key == null) return;
        if ((low != null && key < low) || (high != null && key > high) || (inclusive && !permits(key))) {
            throw new IllegalArgumentException("Endpoint out of range");
        }
    }

    public NavigableMap<Integer, String> range(Integer from, boolean includeFrom, Integer to, boolean includeTo) {
        Integer newLow = reverse ? to : from, newHigh = reverse ? from : to;
        boolean newIncludeLow = reverse ? includeTo : includeFrom;
        boolean newIncludeHigh = reverse ? includeFrom : includeTo;
        checkEndpoint(newLow, newIncludeLow);
        checkEndpoint(newHigh, newIncludeHigh);
        if (newLow != null && newHigh != null && newLow > newHigh) {
            throw new IllegalArgumentException("Endpoints in reverse order");
        }
        return new MapRange(tree, newLow == null ? low : newLow, newLow == null ? includeLow : newIncludeLow,
                newHigh == null ? high : newHigh, newHigh == null ? includeHigh : newIncludeHigh, reverse);
    }

    public NavigableMap<Integer, String> descendingMap() {
        return new MapRange(tree, low, includeLow, high, includeHigh, !reverse);
    }

    public String toString() { return contents(); }
    public boolean equals(Object other) { return sameEntries(other); }
    public int hashCode() { return entryHash(); }
}
