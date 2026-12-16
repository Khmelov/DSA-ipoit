package by.it.group510971.petuk.lesson12;

import java.util.Collection;
import java.util.Comparator;
import java.util.Map;
import java.util.NavigableMap;
import java.util.NavigableSet;
import java.util.Set;
import java.util.SortedMap;

public class MySplayMap implements NavigableMap<Integer, String> {

    private static class Node {
        Integer key;
        String value;
        Node left, right, parent;

        Node(Integer key, String value) {
            this.key = key;
            this.value = value;
        }
    }

    private Node root;
    private int size;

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

    // splay: поднимаем x к корню
    private void splay(Node x) {
        while (x.parent != null) {
            Node p = x.parent;
            Node g = p.parent;
            if (g == null) {
                if (x == p.left) rotateRight(p);
                else rotateLeft(p);
            } else if ((x == p.left) == (p == g.left)) {
                if (x == p.left) { rotateRight(g); rotateRight(p); }
                else { rotateLeft(g); rotateLeft(p); }
            } else {
                if (x == p.left) { rotateRight(p); rotateLeft(g); }
                else { rotateLeft(p); rotateRight(g); }
            }
        }
    }

    private Node findNode(Integer key) {
        Node cur = root;
        Node last = null;
        while (cur != null) {
            last = cur;
            int cmp = key.compareTo(cur.key);
            if (cmp == 0) return cur;
            cur = (cmp < 0) ? cur.left : cur.right;
        }
        if (last != null) splay(last);
        return null;
    }

    @Override
    public String put(Integer key, String value) {
        if (root == null) {
            root = new Node(key, value);
            size++;
            return null;
        }
        Node cur = root;
        Node parent = null;
        int cmp = 0;
        while (cur != null) {
            parent = cur;
            cmp = key.compareTo(cur.key);
            if (cmp == 0) {
                String old = cur.value;
                cur.value = value;
                splay(cur);
                return old;
            }
            cur = (cmp < 0) ? cur.left : cur.right;
        }
        Node z = new Node(key, value);
        z.parent = parent;
        if (cmp < 0) parent.left = z;
        else parent.right = z;
        size++;
        splay(z);
        return null;
    }

    @Override
    public String remove(Object key) {
        Node z = findNode((Integer) key);
        if (z == null) return null;
        splay(z);
        String old = z.value;
        if (z.left == null) {
            root = z.right;
            if (root != null) root.parent = null;
        } else if (z.right == null) {
            root = z.left;
            if (root != null) root.parent = null;
        } else {
            Node leftTree = z.left;
            Node rightTree = z.right;
            leftTree.parent = null;
            rightTree.parent = null;
            // максимум левого поддерева
            Node maxLeft = leftTree;
            while (maxLeft.right != null) maxLeft = maxLeft.right;
            splay(maxLeft);
            maxLeft.right = rightTree;
            rightTree.parent = maxLeft;
            root = maxLeft;
            root.parent = null;
        }
        size--;
        return old;
    }

    @Override
    public String get(Object key) {
        Node n = findNode((Integer) key);
        return n == null ? null : n.value;
    }

    @Override
    public boolean containsKey(Object key) {
        return findNode((Integer) key) != null;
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
        Node cur = root;
        while (cur.left != null) cur = cur.left;
        splay(cur);
        return cur.key;
    }

    @Override
    public Integer lastKey() {
        if (root == null) throw new java.util.NoSuchElementException();
        Node cur = root;
        while (cur.right != null) cur = cur.right;
        splay(cur);
        return cur.key;
    }

    @Override
    public NavigableMap<Integer, String> headMap(Integer toKey, boolean inclusive) {
        MySplayMap res = new MySplayMap();
        headMap(root, toKey, inclusive, res);
        return res;
    }

    private void headMap(Node n, Integer toKey, boolean inclusive, MySplayMap res) {
        if (n == null) return;
        boolean ok = inclusive ? n.key <= toKey : n.key < toKey;
        if (ok) {
            headMap(n.left, toKey, inclusive, res);
            res.put(n.key, n.value);
            headMap(n.right, toKey, inclusive, res);
        } else {
            headMap(n.left, toKey, inclusive, res);
        }
    }

    @Override
    public NavigableMap<Integer, String> tailMap(Integer fromKey, boolean inclusive) {
        MySplayMap res = new MySplayMap();
        tailMap(root, fromKey, inclusive, res);
        return res;
    }

    private void tailMap(Node n, Integer fromKey, boolean inclusive, MySplayMap res) {
        if (n == null) return;
        boolean ok = inclusive ? n.key >= fromKey : n.key > fromKey;
        if (ok) {
            tailMap(n.left, fromKey, inclusive, res);
            res.put(n.key, n.value);
            tailMap(n.right, fromKey, inclusive, res);
        } else {
            tailMap(n.right, fromKey, inclusive, res);
        }
    }

    @Override
    public SortedMap<Integer, String> headMap(Integer toKey) {
        return headMap(toKey, false);
    }

    @Override
    public SortedMap<Integer, String> tailMap(Integer fromKey) {
        return tailMap(fromKey, true);
    }

    @Override
    public Integer lowerKey(Integer key) {
        Node cur = root;
        Integer res = null;
        while (cur != null) {
            if (cur.key < key) { res = cur.key; cur = cur.right; }
            else cur = cur.left;
        }
        return res;
    }

    @Override
    public Integer floorKey(Integer key) {
        Node cur = root;
        Integer res = null;
        while (cur != null) {
            if (cur.key <= key) { res = cur.key; cur = cur.right; }
            else cur = cur.left;
        }
        return res;
    }

    @Override
    public Integer ceilingKey(Integer key) {
        Node cur = root;
        Integer res = null;
        while (cur != null) {
            if (cur.key >= key) { res = cur.key; cur = cur.left; }
            else cur = cur.right;
        }
        return res;
    }

    @Override
    public Integer higherKey(Integer key) {
        Node cur = root;
        Integer res = null;
        while (cur != null) {
            if (cur.key > key) { res = cur.key; cur = cur.left; }
            else cur = cur.right;
        }
        return res;
    }

    @Override public Comparator<? super Integer> comparator() { return null; }
    @Override public SortedMap<Integer, String> subMap(Integer fromKey, Integer toKey) { return null; }
    @Override public NavigableMap<Integer, String> subMap(Integer fromKey, boolean fromInclusive, Integer toKey, boolean toInclusive) { return null; }
    @Override public Entry<Integer, String> lowerEntry(Integer key) { return null; }
    @Override public Entry<Integer, String> floorEntry(Integer key) { return null; }
    @Override public Entry<Integer, String> ceilingEntry(Integer key) { return null; }
    @Override public Entry<Integer, String> higherEntry(Integer key) { return null; }
    @Override public Entry<Integer, String> firstEntry() { return null; }
    @Override public Entry<Integer, String> lastEntry() { return null; }
    @Override public Entry<Integer, String> pollFirstEntry() { return null; }
    @Override public Entry<Integer, String> pollLastEntry() { return null; }
    @Override public NavigableMap<Integer, String> descendingMap() { return null; }
    @Override public NavigableSet<Integer> navigableKeySet() { return null; }
    @Override public NavigableSet<Integer> descendingKeySet() { return null; }
    @Override public void putAll(Map<? extends Integer, ? extends String> m) { }
    @Override public Set<Integer> keySet() { return null; }
    @Override public Collection<String> values() { return null; }
    @Override public Set<Entry<Integer, String>> entrySet() { return null; }
}