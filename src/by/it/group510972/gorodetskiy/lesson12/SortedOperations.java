package by.it.group510972.gorodetskiy.lesson12;

import java.util.Collection;
import java.util.Comparator;
import java.util.NavigableMap;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Set;
import java.util.SortedMap;

public interface SortedOperations extends MapOperations, SortedMap<Integer, String> {
    default Set<Entry<Integer, String>> entrySet() { return MapOperations.super.entrySet(); }
    default Set<Integer> keySet() { return MapOperations.super.keySet(); }
    default Collection<String> values() { return MapOperations.super.values(); }

    default Integer firstKey() {
        Integer key = endpoint(true);
        if (key == null) throw new NoSuchElementException();
        return key;
    }

    default Integer lastKey() {
        Integer key = endpoint(false);
        if (key == null) throw new NoSuchElementException();
        return key;
    }

    default Comparator<? super Integer> comparator() { return null; }
    default SortedMap<Integer, String> headMap(Integer to) { return range(null, false, Objects.requireNonNull(to), false); }
    default SortedMap<Integer, String> tailMap(Integer from) { return range(Objects.requireNonNull(from), true, null, false); }
    default SortedMap<Integer, String> subMap(Integer from, Integer to) {
        return range(Objects.requireNonNull(from), true, Objects.requireNonNull(to), false);
    }

    default NavigableMap<Integer, String> range(Integer from, boolean fromInclusive, Integer to, boolean toInclusive) {
        return new MapRange(tree(), null, false, null, false, false).range(from, fromInclusive, to, toInclusive);
    }
}
