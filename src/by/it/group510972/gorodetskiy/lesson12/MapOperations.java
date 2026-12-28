package by.it.group510972.gorodetskiy.lesson12;

import java.util.AbstractMap;
import java.util.AbstractSet;
import java.util.Collection;
import java.util.ConcurrentModificationException;
import java.util.Iterator;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Set;
import java.util.StringJoiner;

public interface MapOperations extends Map<Integer, String> {
    final class Node {
        int key, height = 1;
        String value;
        Node left, right, parent;
        boolean red = true;

        Node(int key, String value) { this.key = key; this.value = value; }
    }

    abstract class Tree {
        Node root;
        int size, version;

        Node find(int key) {
            Node last = null, node = root;
            while (node != null && node.key != key) {
                last = node;
                node = key < node.key ? node.left : node.right;
            }
            accessed(node == null ? last : node);
            return node;
        }

        Integer neighbor(Integer key, boolean up, boolean inclusive) {
            Node node = root, last = null, candidate = null;
            while (node != null) {
                last = node;
                if (key == null || (up ? node.key > key : node.key < key) || (inclusive && node.key == key)) {
                    candidate = node;
                    if (key != null && node.key == key) break;
                    node = up ? node.left : node.right;
                } else {
                    node = up ? node.right : node.left;
                }
            }
            accessed(candidate == null ? last : candidate);
            return candidate == null ? null : candidate.key;
        }

        void accessed(Node node) {}
        abstract void insert(int key, String value);
        abstract void delete(Node node);
    }

    Tree tree();

    default boolean permits(int key) { return true; }
    default Integer endpoint(boolean first) { return tree().neighbor(null, first, false); }
    default Integer nextKey(int key) { return tree().neighbor(key, true, false); }
    default int size() { return tree().size; }
    default boolean isEmpty() { return size() == 0; }

    private Node locate(Object key) {
        int value = (Integer) Objects.requireNonNull(key);
        return permits(value) ? tree().find(value) : null;
    }

    default String get(Object key) {
        Node node = locate(key);
        return node == null ? null : node.value;
    }

    default boolean containsKey(Object key) { return locate(key) != null; }

    default boolean containsValue(Object value) {
        for (Entry<Integer, String> entry : entrySet()) if (Objects.equals(value, entry.getValue())) return true;
        return false;
    }

    default String put(Integer key, String value) {
        if (!permits(key)) throw new IllegalArgumentException("Key out of range");
        Tree tree = tree();
        Node node = tree.find(key);
        if (node != null) {
            String previous = node.value;
            node.value = value;
            return previous;
        }
        tree.insert(key, value);
        tree.size++;
        tree.version++;
        return null;
    }

    default String remove(Object key) {
        Tree tree = tree();
        Node node = locate(key);
        if (node == null) return null;
        String previous = node.value;
        tree.delete(node);
        tree.size--;
        tree.version++;
        return previous;
    }

    default void clear() {
        Tree tree = tree();
        tree.root = null;
        tree.size = 0;
        tree.version++;
    }

    default void putAll(Map<? extends Integer, ? extends String> map) { map.forEach(this::put); }

    default Set<Entry<Integer, String>> entrySet() {
        return new AbstractSet<>() {
            public int size() { return MapOperations.this.size(); }
            public void clear() { MapOperations.this.clear(); }
            public boolean contains(Object value) {
                if (!(value instanceof Entry<?, ?> entry) || !(entry.getKey() instanceof Integer)) return false;
                Node node = locate(entry.getKey());
                return node != null && Objects.equals(node.value, entry.getValue());
            }
            public boolean remove(Object value) {
                if (!contains(value)) return false;
                MapOperations.this.remove(((Entry<?, ?>) value).getKey());
                return true;
            }
            public Iterator<Entry<Integer, String>> iterator() {
                return new Iterator<>() {
                    Integer next = endpoint(true), current;
                    int expected = tree().version;
                    public boolean hasNext() { return next != null; }
                    public Entry<Integer, String> next() {
                        if (expected != tree().version) throw new ConcurrentModificationException();
                        if (next == null) throw new NoSuchElementException();
                        current = next;
                        next = nextKey(current);
                        return new AbstractMap.SimpleEntry<>(current, get(current)) {
                            public String setValue(String value) {
                                String previous = put(getKey(), value);
                                super.setValue(value);
                                return previous;
                            }
                        };
                    }
                    public void remove() {
                        if (expected != tree().version) throw new ConcurrentModificationException();
                        if (current == null) throw new IllegalStateException();
                        MapOperations.this.remove(current);
                        current = null;
                        expected = tree().version;
                    }
                };
            }
        };
    }

    private AbstractMap<Integer, String> mapView() {
        return new AbstractMap<>() {
            public Set<Entry<Integer, String>> entrySet() { return MapOperations.this.entrySet(); }
            public boolean containsKey(Object key) { return MapOperations.this.containsKey(key); }
            public int size() { return MapOperations.this.size(); }
        };
    }

    default Set<Integer> keySet() { return mapView().keySet(); }
    default Collection<String> values() { return mapView().values(); }
    default boolean sameEntries(Object other) { return this == other || mapView().equals(other); }
    default int entryHash() { return entrySet().hashCode(); }
    default String contents() {
        StringJoiner text = new StringJoiner(", ", "{", "}");
        for (Integer key = endpoint(true); key != null; key = nextKey(key)) {
            text.add(key + "=" + get(key));
        }
        return text.toString();
    }
}
