package by.it.group510972.gorodetskiy.lesson12;

import java.util.AbstractMap;
import java.util.AbstractSet;
import java.util.Comparator;
import java.util.Iterator;
import java.util.NavigableMap;
import java.util.NavigableSet;
import java.util.Objects;
import java.util.SortedMap;
import java.util.SortedSet;

public interface NavigableOperations extends SortedOperations, NavigableMap<Integer, String> {
    default SortedMap<Integer, String> headMap(Integer to) { return SortedOperations.super.headMap(to); }
    default SortedMap<Integer, String> tailMap(Integer from) { return SortedOperations.super.tailMap(from); }
    default SortedMap<Integer, String> subMap(Integer from, Integer to) { return SortedOperations.super.subMap(from, to); }

    default boolean descending() { return false; }

    default Integer boundedNeighbor(int key, boolean up, boolean inclusive) {
        return tree().neighbor(key, up, inclusive);
    }

    default Integer lowerKey(Integer key) { return boundedNeighbor(key, descending(), false); }
    default Integer floorKey(Integer key) { return boundedNeighbor(key, descending(), true); }
    default Integer ceilingKey(Integer key) { return boundedNeighbor(key, !descending(), true); }
    default Integer higherKey(Integer key) { return boundedNeighbor(key, !descending(), false); }

    private Entry<Integer, String> snapshot(Integer key) {
        return key == null ? null : new AbstractMap.SimpleImmutableEntry<>(key, get(key));
    }

    default Entry<Integer, String> lowerEntry(Integer key) { return snapshot(lowerKey(key)); }
    default Entry<Integer, String> floorEntry(Integer key) { return snapshot(floorKey(key)); }
    default Entry<Integer, String> ceilingEntry(Integer key) { return snapshot(ceilingKey(key)); }
    default Entry<Integer, String> higherEntry(Integer key) { return snapshot(higherKey(key)); }
    default Entry<Integer, String> firstEntry() { return snapshot(endpoint(true)); }
    default Entry<Integer, String> lastEntry() { return snapshot(endpoint(false)); }

    default Entry<Integer, String> pollFirstEntry() {
        Entry<Integer, String> entry = firstEntry();
        if (entry != null) remove(entry.getKey());
        return entry;
    }

    default Entry<Integer, String> pollLastEntry() {
        Entry<Integer, String> entry = lastEntry();
        if (entry != null) remove(entry.getKey());
        return entry;
    }

    default NavigableMap<Integer, String> descendingMap() {
        return new MapRange(tree(), null, false, null, false, true);
    }

    default NavigableMap<Integer, String> headMap(Integer to, boolean inclusive) {
        return range(null, false, Objects.requireNonNull(to), inclusive);
    }

    default NavigableMap<Integer, String> tailMap(Integer from, boolean inclusive) {
        return range(Objects.requireNonNull(from), inclusive, null, false);
    }

    default NavigableMap<Integer, String> subMap(Integer from, boolean includeFrom, Integer to, boolean includeTo) {
        return range(Objects.requireNonNull(from), includeFrom, Objects.requireNonNull(to), includeTo);
    }

    default NavigableSet<Integer> navigableKeySet() { return new Keys(this); }
    default NavigableSet<Integer> descendingKeySet() { return new Keys(descendingMap()); }

    final class Keys extends AbstractSet<Integer> implements NavigableSet<Integer> {
        private final NavigableMap<Integer, String> map;
        Keys(NavigableMap<Integer, String> map) { this.map = map; }

        public int size() { return map.size(); }
        public boolean contains(Object key) { return map.containsKey(key); }
        public boolean remove(Object key) {
            if (!map.containsKey(key)) return false;
            map.remove(key);
            return true;
        }
        public void clear() { map.clear(); }
        public Comparator<? super Integer> comparator() { return map.comparator(); }
        public Integer first() { return map.firstKey(); }
        public Integer last() { return map.lastKey(); }
        public Integer lower(Integer key) { return map.lowerKey(key); }
        public Integer floor(Integer key) { return map.floorKey(key); }
        public Integer ceiling(Integer key) { return map.ceilingKey(key); }
        public Integer higher(Integer key) { return map.higherKey(key); }
        public Integer pollFirst() { var e = map.pollFirstEntry(); return e == null ? null : e.getKey(); }
        public Integer pollLast() { var e = map.pollLastEntry(); return e == null ? null : e.getKey(); }
        public Iterator<Integer> iterator() { return map.keySet().iterator(); }
        public Iterator<Integer> descendingIterator() { return descendingSet().iterator(); }
        public NavigableSet<Integer> descendingSet() { return map.descendingKeySet(); }
        public NavigableSet<Integer> headSet(Integer to, boolean inclusive) {
            return map.headMap(to, inclusive).navigableKeySet();
        }
        public NavigableSet<Integer> tailSet(Integer from, boolean inclusive) {
            return map.tailMap(from, inclusive).navigableKeySet();
        }
        public NavigableSet<Integer> subSet(Integer from, boolean a, Integer to, boolean b) {
            return map.subMap(from, a, to, b).navigableKeySet();
        }
        public SortedSet<Integer> headSet(Integer to) { return headSet(to, false); }
        public SortedSet<Integer> tailSet(Integer from) { return tailSet(from, true); }
        public SortedSet<Integer> subSet(Integer from, Integer to) { return subSet(from, true, to, false); }
    }
}
