package by.it.group510971.stryhelski.lesson12;

import java.util.*;

public class MySplayMap implements NavigableMap<Integer, String> {
    private static class Node {
        int key;
        String value;
        Node left, right;

        Node(int key, String value) {
            this.key = key;
            this.value = value;
        }
    }

    private Node root;
    private int size;

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public void clear() {
        root = null;
        size = 0;
    }

    public boolean containsKey(Object key) {
        return find((Integer) key) != null;
    }

    public String get(Object key) {
        Node n = find((Integer) key);
        return n == null ? null : n.value;
    }

    public String put(Integer key, String value) {
        Node old = find(key);
        if (old != null) {
            String result = old.value;
            old.value = value;
            return result;
        }
        root = insert(root, key, value);
        size++;
        return null;
    }

    public String remove(Object key) {
        Node n = find((Integer) key);
        if (n == null) return null;
        String old = n.value;
        root = delete(root, (Integer) key);
        size--;
        return old;
    }

    public void putAll(Map<? extends Integer, ? extends String> m) {
        m.forEach(this::put);
    }

    public Set<Integer> keySet() {
        throw new UnsupportedOperationException();
    }

    public Collection<String> values() {
        throw new UnsupportedOperationException();
    }

    public Set<Entry<Integer, String>> entrySet() {
        throw new UnsupportedOperationException();
    }

    private Node min(Node n) {
        while (n.left != null) n = n.left;
        return n;
    }

    private boolean walk(java.util.function.Predicate<Node> visit) {
        Node[] stack = new Node[16];
        int top = 0;
        Node n = root;
        while (top > 0 || n != null) {
            while (n != null) {
                if (top == stack.length) stack = Arrays.copyOf(stack, top * 2);
                stack[top++] = n;
                n = n.left;
            }
            n = stack[--top];
            if (visit.test(n)) return true;
            n = n.right;
        }
        return false;
    }

    public boolean containsValue(Object v) {
        return walk(n -> Objects.equals(v, n.value));
    }

    public String toString() {
        StringBuilder s = new StringBuilder("{");
        walk(
                n -> {
                    if (s.length() > 1) s.append(", ");
                    s.append(n.key).append('=').append(n.value);
                    return false;
                });
        return s.append('}').toString();
    }

    // Разделяем дерево на две цепочки и собираем вокруг найденного узла.
    private Node splay(Node n, int key) {
        if (n == null) return null;
        Node dummy = new Node(0, null), smaller = dummy, larger = dummy;
        while (true) {
            if (key < n.key && n.left != null) {
                if (key < n.left.key) {
                    Node x = n.left;
                    n.left = x.right;
                    x.right = n;
                    n = x;
                    if (n.left == null) break;
                }
                larger.left = n;
                larger = n;
                n = n.left;
            } else if (key > n.key && n.right != null) {
                if (key > n.right.key) {
                    Node x = n.right;
                    n.right = x.left;
                    x.left = n;
                    n = x;
                    if (n.right == null) break;
                }
                smaller.right = n;
                smaller = n;
                n = n.right;
            } else break;
        }
        smaller.right = n.left;
        larger.left = n.right;
        n.left = dummy.right;
        n.right = dummy.left;
        return n;
    }

    private Node find(int key) {
        root = splay(root, key);
        return root != null && root.key == key ? root : null;
    }

    private Node insert(Node n, int key, String value) {
        Node x = new Node(key, value);
        if (n == null) return x;
        if (key < n.key) {
            x.left = n.left;
            n.left = null;
            x.right = n;
        } else {
            x.right = n.right;
            n.right = null;
            x.left = n;
        }
        return x;
    }

    private Node delete(Node n, int key) {
        if (n.left == null) return n.right;
        Node x = splay(n.left, key);
        x.right = n.right;
        return x;
    }

    public Comparator<? super Integer> comparator() {
        return null;
    }

    public Integer firstKey() {
        if (root == null) throw new NoSuchElementException();
        return min(root).key;
    }

    public Integer lastKey() {
        if (root == null) throw new NoSuchElementException();
        Node n = root;
        while (n.right != null) n = n.right;
        return n.key;
    }

    public SortedMap<Integer, String> headMap(Integer k) {
        return range(null, false, k, false);
    }

    public SortedMap<Integer, String> tailMap(Integer k) {
        return range(k, true, null, false);
    }

    public SortedMap<Integer, String> subMap(Integer a, Integer b) {
        return range(a, true, b, false);
    }

    private MySplayMap range(Integer a, boolean ai, Integer b, boolean bi) {
        if (a != null && b != null && a > b) throw new IllegalArgumentException();
        MySplayMap result = new MySplayMap();
        walk(
                n -> {
                    if (b != null && (n.key > b || !bi && n.key == b)) return true;
                    if (a == null || n.key > a || ai && n.key == a) result.put(n.key, n.value);
                    return false;
                });
        return result;
    }

    private Integer near(int key, boolean lower, boolean equal) {
        Node n = root, result = null;
        while (n != null) {
            if (equal && n.key == key) {
                result = n;
                break;
            }
            if (lower ? n.key < key : n.key > key) {
                result = n;
                n = lower ? n.right : n.left;
            } else n = lower ? n.left : n.right;
        }
        if (result == null) return null;
        root = splay(root, result.key);
        return result.key;
    }

    public Integer lowerKey(Integer k) {
        return near(k, true, false);
    }

    public Integer floorKey(Integer k) {
        return near(k, true, true);
    }

    public Integer ceilingKey(Integer k) {
        return near(k, false, true);
    }

    public Integer higherKey(Integer k) {
        return near(k, false, false);
    }

    private Entry<Integer, String> entry(Integer k) {
        return k == null ? null : new AbstractMap.SimpleImmutableEntry<>(k, get(k));
    }

    public Entry<Integer, String> firstEntry() {
        return isEmpty() ? null : entry(firstKey());
    }

    public Entry<Integer, String> lastEntry() {
        return isEmpty() ? null : entry(lastKey());
    }

    public Entry<Integer, String> pollFirstEntry() {
        var e = firstEntry();
        if (e != null) remove(e.getKey());
        return e;
    }

    public Entry<Integer, String> pollLastEntry() {
        var e = lastEntry();
        if (e != null) remove(e.getKey());
        return e;
    }

    public NavigableMap<Integer, String> headMap(Integer k, boolean inclusive) {
        return range(null, false, k, inclusive);
    }

    public NavigableMap<Integer, String> tailMap(Integer k, boolean inclusive) {
        return range(k, inclusive, null, false);
    }

    public NavigableMap<Integer, String> subMap(Integer a, boolean ai, Integer b, boolean bi) {
        return range(a, ai, b, bi);
    }

    public NavigableSet<Integer> navigableKeySet() {
        throw new UnsupportedOperationException();
    }

    public NavigableSet<Integer> descendingKeySet() {
        throw new UnsupportedOperationException();
    }

    public NavigableMap<Integer, String> descendingMap() {
        throw new UnsupportedOperationException();
    }

    public Entry<Integer, String> lowerEntry(Integer k) {
        return entry(lowerKey(k));
    }

    public Entry<Integer, String> floorEntry(Integer k) {
        return entry(floorKey(k));
    }

    public Entry<Integer, String> ceilingEntry(Integer k) {
        return entry(ceilingKey(k));
    }

    public Entry<Integer, String> higherEntry(Integer k) {
        return entry(higherKey(k));
    }
}
