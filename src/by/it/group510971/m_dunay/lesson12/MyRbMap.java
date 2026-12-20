package by.it.group510971.m_dunay.lesson12;

import java.util.*;

public class MyRbMap implements SortedMap<Integer, String> {
    private static final boolean RED = true;
    private static final boolean BLACK = false;

    private class Node {
        Integer key;
        String value;
        Node left, right, parent;
        boolean color;

        Node(Integer key, String value) {
            this.key = key;
            this.value = value;
            this.color = RED;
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

    private void rotateRight(Node x) {
        Node y = x.left;
        x.left = y.right;
        if (y.right != null) y.right.parent = x;
        y.parent = x.parent;
        if (x.parent == null) root = y;
        else if (x == x.parent.right) x.parent.right = y;
        else x.parent.left = y;
        y.right = x;
        x.parent = y;
    }

    private void insertFixup(Node z) {
        while (z.parent != null && z.parent.color == RED) {
            Node g = z.parent.parent;
            if (z.parent == g.left) {
                Node u = g.right;
                if (u != null && u.color == RED) {
                    z.parent.color = BLACK;
                    u.color = BLACK;
                    g.color = RED;
                    z = g;
                } else {
                    if (z == z.parent.right) {
                        z = z.parent;
                        rotateLeft(z);
                    }
                    z.parent.color = BLACK;
                    g.color = RED;
                    rotateRight(g);
                }
            } else {
                Node u = g.left;
                if (u != null && u.color == RED) {
                    z.parent.color = BLACK;
                    u.color = BLACK;
                    g.color = RED;
                    z = g;
                } else {
                    if (z == z.parent.left) {
                        z = z.parent;
                        rotateRight(z);
                    }
                    z.parent.color = BLACK;
                    g.color = RED;
                    rotateLeft(g);
                }
            }
        }
        root.color = BLACK;
    }

    private Node minimum(Node n) {
        while (n.left != null) n = n.left;
        return n;
    }

    private void transplant(Node u, Node v) {
        if (u.parent == null) root = v;
        else if (u == u.parent.left) u.parent.left = v;
        else u.parent.right = v;
        if (v != null) v.parent = u.parent;
    }

    private void deleteNode(Node z) {
        Node y = z;
        boolean yOriginalColor = y.color;
        Node x;
        Node xParent;
        boolean xIsLeft;

        if (z.left == null) {
            x = z.right;
            xParent = z.parent;
            xIsLeft = (z.parent != null && z == z.parent.left);
            transplant(z, z.right);
        } else if (z.right == null) {
            x = z.left;
            xParent = z.parent;
            xIsLeft = (z.parent != null && z == z.parent.left);
            transplant(z, z.left);
        } else {
            y = minimum(z.right);
            yOriginalColor = y.color;
            x = y.right;
            if (y.parent == z) {
                xParent = y;
                xIsLeft = false;
            } else {
                xParent = y.parent;
                xIsLeft = (y == y.parent.left);
                transplant(y, y.right);
                y.right = z.right;
                y.right.parent = y;
            }
            transplant(z, y);
            y.left = z.left;
            y.left.parent = y;
            y.color = z.color;
        }

        if (yOriginalColor == BLACK) {
            deleteFixup(x, xParent, xIsLeft);
        }
    }

    private void deleteFixup(Node x, Node parent, boolean isLeft) {
        while (x != root && (x == null || x.color == BLACK)) {
            if (parent == null) break;
            if (isLeft) {
                Node w = parent.right;
                if (w != null && w.color == RED) {
                    w.color = BLACK;
                    parent.color = RED;
                    rotateLeft(parent);
                    w = parent.right;
                }
                if (w == null) break;
                if ((w.left == null || w.left.color == BLACK) &&
                        (w.right == null || w.right.color == BLACK)) {
                    w.color = RED;
                    x = parent;
                    parent = parent.parent;
                    if (parent != null) isLeft = (x == parent.left);
                } else {
                    if (w.right == null || w.right.color == BLACK) {
                        if (w.left != null) w.left.color = BLACK;
                        w.color = RED;
                        rotateRight(w);
                        w = parent.right;
                    }
                    w.color = parent.color;
                    parent.color = BLACK;
                    if (w.right != null) w.right.color = BLACK;
                    rotateLeft(parent);
                    x = root;
                }
            } else {
                Node w = parent.left;
                if (w != null && w.color == RED) {
                    w.color = BLACK;
                    parent.color = RED;
                    rotateRight(parent);
                    w = parent.left;
                }
                if (w == null) break;
                if ((w.left == null || w.left.color == BLACK) &&
                        (w.right == null || w.right.color == BLACK)) {
                    w.color = RED;
                    x = parent;
                    parent = parent.parent;
                    if (parent != null) isLeft = (x == parent.left);
                } else {
                    if (w.left == null || w.left.color == BLACK) {
                        if (w.right != null) w.right.color = BLACK;
                        w.color = RED;
                        rotateLeft(w);
                        w = parent.left;
                    }
                    w.color = parent.color;
                    parent.color = BLACK;
                    if (w.left != null) w.left.color = BLACK;
                    rotateRight(parent);
                    x = root;
                }
            }
        }
        if (x != null) x.color = BLACK;
    }

    private Node findNode(Integer key) {
        Node cur = root;
        while (cur != null) {
            int cmp = key.compareTo(cur.key);
            if (cmp == 0) return cur;
            cur = cmp < 0 ? cur.left : cur.right;
        }
        return null;
    }

    @Override
    public String put(Integer key, String value) {
        Node y = null;
        Node x = root;
        while (x != null) {
            y = x;
            int cmp = key.compareTo(x.key);
            if (cmp == 0) {
                String old = x.value;
                x.value = value;
                return old;
            }
            x = cmp < 0 ? x.left : x.right;
        }
        Node z = new Node(key, value);
        z.parent = y;
        if (y == null) root = z;
        else if (key.compareTo(y.key) < 0) y.left = z;
        else y.right = z;
        size++;
        insertFixup(z);
        return null;
    }

    @Override
    public String get(Object key) {
        if (!(key instanceof Integer)) return null;
        Node n = findNode((Integer) key);
        return n == null ? null : n.value;
    }

    @Override
    public boolean containsKey(Object key) {
        if (!(key instanceof Integer)) return false;
        return findNode((Integer) key) != null;
    }

    @Override
    public boolean containsValue(Object value) {
        return containsValueHelper(root, value);
    }

    private boolean containsValueHelper(Node node, Object value) {
        if (node == null) return false;
        if (value == null ? node.value == null : value.equals(node.value)) return true;
        return containsValueHelper(node.left, value) || containsValueHelper(node.right, value);
    }

    @Override
    public String remove(Object key) {
        if (!(key instanceof Integer)) return null;
        Node n = findNode((Integer) key);
        if (n == null) return null;
        String old = n.value;
        deleteNode(n);
        size--;
        return old;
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
        if (root == null) throw new NoSuchElementException();
        return minimum(root).key;
    }

    @Override
    public Integer lastKey() {
        if (root == null) throw new NoSuchElementException();
        Node cur = root;
        while (cur.right != null) cur = cur.right;
        return cur.key;
    }

    @Override
    public Comparator<? super Integer> comparator() { return null; }

    @Override
    public SortedMap<Integer, String> headMap(Integer toKey) {
        MyRbMap result = new MyRbMap();
        addHeadMap(root, toKey, result);
        return result;
    }

    private void addHeadMap(Node node, Integer toKey, MyRbMap result) {
        if (node == null) return;
        if (node.key.compareTo(toKey) < 0) {
            addHeadMap(node.left, toKey, result);
            result.put(node.key, node.value);
            addHeadMap(node.right, toKey, result);
        } else {
            addHeadMap(node.left, toKey, result);
        }
    }

    @Override
    public SortedMap<Integer, String> tailMap(Integer fromKey) {
        MyRbMap result = new MyRbMap();
        addTailMap(root, fromKey, result);
        return result;
    }

    private void addTailMap(Node node, Integer fromKey, MyRbMap result) {
        if (node == null) return;
        if (node.key.compareTo(fromKey) >= 0) {
            addTailMap(node.left, fromKey, result);
            result.put(node.key, node.value);
            addTailMap(node.right, fromKey, result);
        } else {
            addTailMap(node.right, fromKey, result);
        }
    }

    @Override
    public SortedMap<Integer, String> subMap(Integer fromKey, Integer toKey) {
        MyRbMap result = new MyRbMap();
        addSubMap(root, fromKey, toKey, result);
        return result;
    }

    private void addSubMap(Node node, Integer fromKey, Integer toKey, MyRbMap result) {
        if (node == null) return;
        if (node.key.compareTo(fromKey) >= 0 && node.key.compareTo(toKey) < 0) {
            addSubMap(node.left, fromKey, toKey, result);
            result.put(node.key, node.value);
            addSubMap(node.right, fromKey, toKey, result);
        } else if (node.key.compareTo(fromKey) < 0) {
            addSubMap(node.right, fromKey, toKey, result);
        } else {
            addSubMap(node.left, fromKey, toKey, result);
        }
    }

    private Node[] collectNodes() {
        Node[] arr = new Node[size];
        fillArray(root, arr, 0);
        return arr;
    }

    private int fillArray(Node n, Node[] arr, int i) {
        if (n == null) return i;
        i = fillArray(n.left, arr, i);
        arr[i++] = n;
        i = fillArray(n.right, arr, i);
        return i;
    }

    @Override
    public void putAll(Map<? extends Integer, ? extends String> m) {
        for (Map.Entry<? extends Integer, ? extends String> e : m.entrySet()) {
            put(e.getKey(), e.getValue());
        }
    }

    @Override
    public Set<Map.Entry<Integer, String>> entrySet() {
        return new AbstractSet<Map.Entry<Integer, String>>() {
            @Override
            public Iterator<Map.Entry<Integer, String>> iterator() {
                final Node[] arr = collectNodes();
                return new Iterator<Map.Entry<Integer, String>>() {
                    private int i = 0;
                    @Override public boolean hasNext() { return i < arr.length; }
                    @Override
                    public Map.Entry<Integer, String> next() {
                        final Node n = arr[i++];
                        return new Map.Entry<Integer, String>() {
                            @Override public Integer getKey() { return n.key; }
                            @Override public String getValue() { return n.value; }
                            @Override
                            public String setValue(String v) {
                                String old = n.value;
                                n.value = v;
                                return old;
                            }
                        };
                    }
                };
            }
            @Override public int size() { return size; }
        };
    }

    @Override
    public Set<Integer> keySet() {
        return new AbstractSet<Integer>() {
            @Override
            public Iterator<Integer> iterator() {
                final Node[] arr = collectNodes();
                return new Iterator<Integer>() {
                    private int i = 0;
                    @Override public boolean hasNext() { return i < arr.length; }
                    @Override public Integer next() { return arr[i++].key; }
                };
            }
            @Override public int size() { return size; }
        };
    }

    @Override
    public Collection<String> values() {
        return new AbstractCollection<String>() {
            @Override
            public Iterator<String> iterator() {
                final Node[] arr = collectNodes();
                return new Iterator<String>() {
                    private int i = 0;
                    @Override public boolean hasNext() { return i < arr.length; }
                    @Override public String next() { return arr[i++].value; }
                };
            }
            @Override public int size() { return size; }
        };
    }

    @Override
    public String toString() {
        if (size == 0) return "{}";
        Node[] arr = collectNodes();
        StringBuilder sb = new StringBuilder("{");
        for (int i = 0; i < arr.length; i++) {
            if (i > 0) sb.append(", ");
            sb.append(arr[i].key).append("=").append(arr[i].value);
        }
        return sb.append("}").toString();
    }
}