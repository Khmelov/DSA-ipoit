package by.it.group510971.stryhelski.lesson12;

import java.util.*;

public class MyRbMap implements SortedMap<Integer, String> {
    private static class Node {
        int key;
        String value;
        Node left, right;
        boolean red = true;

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
        root.red = false;
        size++;
        return null;
    }

    public String remove(Object key) {
        Node n = find((Integer) key);
        if (n == null) return null;
        String old = n.value;
        if (!red(root.left) && !red(root.right)) root.red = true;
        root = delete(root, (Integer) key);
        if (root != null) root.red = false;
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

    private boolean red(Node n) {
        return n != null && n.red;
    }

    private Node left(Node n) {
        Node x = n.right;
        n.right = x.left;
        x.left = n;
        x.red = n.red;
        n.red = true;
        return x;
    }

    private Node right(Node n) {
        Node x = n.left;
        n.left = x.right;
        x.right = n;
        x.red = n.red;
        n.red = true;
        return x;
    }

    private void flip(Node n) {
        n.red = !n.red;
        n.left.red = !n.left.red;
        n.right.red = !n.right.red;
    }

    private Node balance(Node n) {
        if (red(n.right) && !red(n.left)) n = left(n);
        if (red(n.left) && red(n.left.left)) n = right(n);
        if (red(n.left) && red(n.right)) flip(n);
        return n;
    }

    // Перед спуском переносим красное ребро к удаляемому ключу.
    private Node delete(Node n, int key) {
        if (key < n.key) {
            if (!red(n.left) && !red(n.left.left)) {
                flip(n);
                if (red(n.right.left)) {
                    n.right = right(n.right);
                    n = left(n);
                    flip(n);
                }
            }
            n.left = delete(n.left, key);
        } else {
            if (red(n.left)) n = right(n);
            if (key == n.key && n.right == null) return null;
            if (!red(n.right) && !red(n.right.left)) {
                flip(n);
                if (red(n.left.left)) {
                    n = right(n);
                    flip(n);
                }
            }
            if (key == n.key) {
                Node next = min(n.right);
                n.key = next.key;
                n.value = next.value;
                key = n.key;
            }
            n.right = delete(n.right, key);
        }
        return balance(n);
    }

    private Node find(int key) {
        Node n = root;
        while (n != null && key != n.key) n = key < n.key ? n.left : n.right;
        return n;
    }

    private Node insert(Node n, int key, String value) {
        if (n == null) return new Node(key, value);
        if (key < n.key) n.left = insert(n.left, key, value);
        else n.right = insert(n.right, key, value);
        return balance(n);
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

    private MyRbMap range(Integer a, boolean ai, Integer b, boolean bi) {
        if (a != null && b != null && a > b) throw new IllegalArgumentException();
        MyRbMap result = new MyRbMap();
        walk(
                n -> {
                    if (b != null && (n.key > b || !bi && n.key == b)) return true;
                    if (a == null || n.key > a || ai && n.key == a) result.put(n.key, n.value);
                    return false;
                });
        return result;
    }
}
