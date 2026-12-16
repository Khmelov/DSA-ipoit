package by.it.group510971.petuk.lesson12;

import java.util.Collection;
import java.util.Comparator;
import java.util.Map;
import java.util.Set;
import java.util.SortedMap;

public class MyRbMap implements SortedMap<Integer, String> {

    private static final boolean RED = true;
    private static final boolean BLACK = false;

    private static class Node {
        Integer key;
        String value;
        Node left, right, parent;
        boolean color;

        Node(Integer key, String value, boolean color) {
            this.key = key;
            this.value = value;
            this.color = color;
        }
    }

    private Node root;
    private int size;

    private boolean isRed(Node n) { return n != null && n.color == RED; }

    private void rotateLeft(Node x) {
        Node y = x.right;
        x.right = y.left;
        if (y.left != null) y.left.parent = x;
        y.parent = x.parent;
        if (x.parent == null) root = y;
        else if (x == x.parent.left) x.parent.left = y;
        else x.parent.right = y;
        y.left = x;
        x.parent = y;
    }

    private void rotateRight(Node y) {
        Node x = y.left;
        y.left = x.right;
        if (x.right != null) x.right.parent = y;
        x.parent = y.parent;
        if (y.parent == null) root = x;
        else if (y == y.parent.right) y.parent.right = x;
        else y.parent.left = x;
        x.right = y;
        y.parent = x;
    }

    private void fixInsert(Node z) {
        while (z.parent != null && isRed(z.parent)) {
            Node p = z.parent;
            Node g = p.parent;
            if (p == g.left) {
                Node u = g.right;
                if (isRed(u)) {
                    p.color = BLACK;
                    u.color = BLACK;
                    g.color = RED;
                    z = g;
                } else {
                    if (z == p.right) {
                        rotateLeft(p);
                        z = p;
                        p = z.parent;
                    }
                    p.color = BLACK;
                    g.color = RED;
                    rotateRight(g);
                }
            } else {
                Node u = g.left;
                if (isRed(u)) {
                    p.color = BLACK;
                    u.color = BLACK;
                    g.color = RED;
                    z = g;
                } else {
                    if (z == p.left) {
                        rotateRight(p);
                        z = p;
                        p = z.parent;
                    }
                    p.color = BLACK;
                    g.color = RED;
                    rotateLeft(g);
                }
            }
        }
        root.color = BLACK;
    }

    private Node find(Integer key) {
        Node cur = root;
        while (cur != null) {
            int cmp = key.compareTo(cur.key);
            if (cmp == 0) return cur;
            cur = (cmp < 0) ? cur.left : cur.right;
        }
        return null;
    }

    @Override
    public String put(Integer key, String value) {
        Node existing = find(key);
        if (existing != null) {
            String old = existing.value;
            existing.value = value;
            return old;
        }
        Node z = new Node(key, value, RED);
        Node y = null;
        Node x = root;
        while (x != null) {
            y = x;
            x = (key.compareTo(x.key) < 0) ? x.left : x.right;
        }
        z.parent = y;
        if (y == null) root = z;
        else if (key.compareTo(y.key) < 0) y.left = z;
        else y.right = z;
        size++;
        fixInsert(z);
        return null;
    }

    private void transplant(Node u, Node v) {
        if (u.parent == null) root = v;
        else if (u == u.parent.left) u.parent.left = v;
        else u.parent.right = v;
        if (v != null) v.parent = u.parent;
    }

    private Node min(Node n) {
        while (n.left != null) n = n.left;
        return n;
    }

    private void fixDelete(Node x, Node parent) {
        while (x != root && !isRed(x)) {
            if (x == (parent == null ? null : parent.left)) {
                Node w = parent.right;
                if (isRed(w)) {
                    w.color = BLACK;
                    parent.color = RED;
                    rotateLeft(parent);
                    w = parent.right;
                }
                if (!isRed(w.left) && !isRed(w.right)) {
                    w.color = RED;
                    x = parent;
                    parent = x.parent;
                } else {
                    if (!isRed(w.right)) {
                        w.left.color = BLACK;
                        w.color = RED;
                        rotateRight(w);
                        w = parent.right;
                    }
                    w.color = parent.color;
                    parent.color = BLACK;
                    w.right.color = BLACK;
                    rotateLeft(parent);
                    x = root;
                    break;
                }
            } else {
                Node w = parent.left;
                if (isRed(w)) {
                    w.color = BLACK;
                    parent.color = RED;
                    rotateRight(parent);
                    w = parent.left;
                }
                if (!isRed(w.left) && !isRed(w.right)) {
                    w.color = RED;
                    x = parent;
                    parent = x.parent;
                } else {
                    if (!isRed(w.left)) {
                        w.right.color = BLACK;
                        w.color = RED;
                        rotateLeft(w);
                        w = parent.left;
                    }
                    w.color = parent.color;
                    parent.color = BLACK;
                    w.left.color = BLACK;
                    rotateRight(parent);
                    x = root;
                    break;
                }
            }
        }
        if (x != null) x.color = BLACK;
    }

    @Override
    public String remove(Object key) {
        Node z = find((Integer) key);
        if (z == null) return null;
        String old = z.value;
        Node y = z;
        boolean yOrigColor = y.color;
        Node x, xParent;
        if (z.left == null) {
            x = z.right;
            xParent = z.parent;
            transplant(z, z.right);
        } else if (z.right == null) {
            x = z.left;
            xParent = z.parent;
            transplant(z, z.left);
        } else {
            y = min(z.right);
            yOrigColor = y.color;
            x = y.right;
            if (y.parent == z) {
                xParent = y;
                if (x != null) x.parent = y;
            } else {
                xParent = y.parent;
                transplant(y, y.right);
                y.right = z.right;
                y.right.parent = y;
            }
            transplant(z, y);
            y.left = z.left;
            y.left.parent = y;
            y.color = z.color;
        }
        size--;
        if (!yOrigColor && xParent != null) fixDelete(x, xParent);
        return old;
    }

    @Override
    public String get(Object key) {
        Node n = find((Integer) key);
        return n == null ? null : n.value;
    }

    @Override
    public boolean containsKey(Object key) {
        return find((Integer) key) != null;
    }

    @Override
    public boolean containsValue(Object value) {
        return containsValue(root, value);
    }

    private boolean containsValue(Node n, Object value) {
        if (n == null) return false;
        if (eq(n.value, value)) return true;
        return containsValue(n.left, value) || containsValue(n.right, value);
    }

    private boolean eq(Object a, Object b) {
        return a == null ? b == null : a.equals(b);
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("{");
        boolean[] first = {true};
        inorder(root, sb, first);
        sb.append("}");
        return sb.toString();
    }

    private void inorder(Node n, StringBuilder sb, boolean[] first) {
        if (n == null) return;
        inorder(n.left, sb, first);
        if (!first[0]) sb.append(", ");
        sb.append(n.key).append("=").append(n.value);
        first[0] = false;
        inorder(n.right, sb, first);
    }

    @Override
    public int size() { return size; }

    @Override
    public boolean isEmpty() { return size == 0; }

    @Override
    public void clear() {
        root = null;
        size = 0;
    }

    @Override
    public Integer firstKey() {
        if (root == null) throw new java.util.NoSuchElementException();
        return min(root).key;
    }

    @Override
    public Integer lastKey() {
        if (root == null) throw new java.util.NoSuchElementException();
        Node cur = root;
        while (cur.right != null) cur = cur.right;
        return cur.key;
    }

    @Override
    public SortedMap<Integer, String> headMap(Integer toKey) {
        MyRbMap res = new MyRbMap();
        headMap(root, toKey, res);
        return res;
    }

    private void headMap(Node n, Integer toKey, MyRbMap res) {
        if (n == null) return;
        if (n.key < toKey) {
            headMap(n.left, toKey, res);
            res.put(n.key, n.value);
            headMap(n.right, toKey, res);
        } else {
            headMap(n.left, toKey, res);
        }
    }

    @Override
    public SortedMap<Integer, String> tailMap(Integer fromKey) {
        MyRbMap res = new MyRbMap();
        tailMap(root, fromKey, res);
        return res;
    }

    private void tailMap(Node n, Integer fromKey, MyRbMap res) {
        if (n == null) return;
        if (n.key >= fromKey) {
            tailMap(n.left, fromKey, res);
            res.put(n.key, n.value);
            tailMap(n.right, fromKey, res);
        } else {
            tailMap(n.right, fromKey, res);
        }
    }

    @Override public Comparator<? super Integer> comparator() { return null; }
    @Override public SortedMap<Integer, String> subMap(Integer fromKey, Integer toKey) { return null; }
    @Override public void putAll(Map<? extends Integer, ? extends String> m) { }
    @Override public Set<Integer> keySet() { return null; }
    @Override public Collection<String> values() { return null; }
    @Override public Set<Entry<Integer, String>> entrySet() { return null; }
}