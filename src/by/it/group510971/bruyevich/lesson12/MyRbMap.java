package by.it.group510971.bruyevich.lesson12;

import java.util.*;

@SuppressWarnings({"rawtypes", "unchecked"})
public class MyRbMap implements SortedMap {
    private static class Node {
        int key;
        String value;
        boolean red = true;
        Node left, right, parent;

        Node(int k, String v, Node p) {
            key = k;
            value = v;
            parent = p;
        }
    }

    private Node root;
    private int size;

    private boolean red(Node n) {
        return n != null && n.red;
    }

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
        else if (y == y.parent.left) y.parent.left = x;
        else y.parent.right = x;
        x.right = y;
        y.parent = x;
    }

    @Override
    public Object put(Object key, Object value) {
        int k = (Integer) Objects.requireNonNull(key);
        String v = (String) value;
        Node p = null, n = root;
        while (n != null) {
            p = n;
            if (k == n.key) {
                String old = n.value;
                n.value = v;
                return old;
            }
            n = k < n.key ? n.left : n.right;
        }
        Node x = new Node(k, v, p);
        if (p == null) root = x;
        else if (k < p.key) p.left = x;
        else p.right = x;
        size++;
        fixInsert(x);
        return null;
    }

    private void fixInsert(Node x) {
        while (x.parent != null && x.parent.red) {
            Node p = x.parent, g = p.parent;
            if (p == g.left) {
                Node u = g.right;
                if (red(u)) {
                    p.red = false;
                    u.red = false;
                    g.red = true;
                    x = g;
                } else {
                    if (x == p.right) {
                        x = p;
                        rotateLeft(x);
                        p = x.parent;
                        g = p.parent;
                    }
                    p.red = false;
                    g.red = true;
                    rotateRight(g);
                }
            } else {
                Node u = g.left;
                if (red(u)) {
                    p.red = false;
                    u.red = false;
                    g.red = true;
                    x = g;
                } else {
                    if (x == p.left) {
                        x = p;
                        rotateRight(x);
                        p = x.parent;
                        g = p.parent;
                    }
                    p.red = false;
                    g.red = true;
                    rotateLeft(g);
                }
            }
        }
        root.red = false;
    }

    private Node find(int k) {
        Node n = root;
        while (n != null && n.key != k) n = k < n.key ? n.left : n.right;
        return n;
    }

    @Override
    public Object get(Object key) {
        return key instanceof Integer k && find(k) != null ? find(k).value : null;
    }

    @Override
    public boolean containsKey(Object key) {
        return key instanceof Integer k && find(k) != null;
    }

    @Override
    public boolean containsValue(Object v) {
        for (Object x : values()) if (Objects.equals(x, v)) return true;
        return false;
    }

    @Override
    public Object remove(Object key) {
        if (!(key instanceof Integer k)) return null;
        Node z = find(k);
        if (z == null) return null;
        String old = z.value;
        Node y = z;
        boolean wasRed = y.red;
        Node x, p;
        if (z.left == null) {
            x = z.right;
            p = z.parent;
            transplant(z, z.right);
        } else if (z.right == null) {
            x = z.left;
            p = z.parent;
            transplant(z, z.left);
        } else {
            y = minimum(z.right);
            wasRed = y.red;
            x = y.right;
            if (y.parent == z) {
                p = y;
                if (x != null) x.parent = y;
            } else {
                p = y.parent;
                transplant(y, y.right);
                y.right = z.right;
                y.right.parent = y;
            }
            transplant(z, y);
            y.left = z.left;
            y.left.parent = y;
            y.red = z.red;
        }
        size--;
        if (!wasRed) fixDelete(x, p);
        return old;
    }

    private void transplant(Node a, Node b) {
        if (a.parent == null) root = b;
        else if (a == a.parent.left) a.parent.left = b;
        else a.parent.right = b;
        if (b != null) b.parent = a.parent;
    }

    private Node minimum(Node n) {
        while (n.left != null) n = n.left;
        return n;
    }

    private void fixDelete(Node x, Node p) {
        while (x != root && !red(x)) {
            if (p == null) break;
            if (x == p.left) {
                Node w = p.right;
                if (w == null) {
                    x = p;
                    p = x.parent;
                    continue;
                }
                if (w.red) {
                    w.red = false;
                    p.red = true;
                    rotateLeft(p);
                    w = p.right;
                }
                if (!red(w.left) && !red(w.right)) {
                    w.red = true;
                    x = p;
                    p = x.parent;
                } else {
                    if (!red(w.right)) {
                        if (w.left != null) w.left.red = false;
                        w.red = true;
                        rotateRight(w);
                        w = p.right;
                    }
                    w.red = p.red;
                    p.red = false;
                    if (w.right != null) w.right.red = false;
                    rotateLeft(p);
                    x = root;
                    p = null;
                }
            } else {
                Node w = p.left;
                if (w == null) {
                    x = p;
                    p = x.parent;
                    continue;
                }
                if (w.red) {
                    w.red = false;
                    p.red = true;
                    rotateRight(p);
                    w = p.left;
                }
                if (!red(w.right) && !red(w.left)) {
                    w.red = true;
                    x = p;
                    p = x.parent;
                } else {
                    if (!red(w.left)) {
                        if (w.right != null) w.right.red = false;
                        w.red = true;
                        rotateLeft(w);
                        w = p.left;
                    }
                    w.red = p.red;
                    p.red = false;
                    if (w.left != null) w.left.red = false;
                    rotateRight(p);
                    x = root;
                    p = null;
                }
            }
        }
        if (x != null) x.red = false;
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    @Override
    public void clear() {
        root = null;
        size = 0;
    }

    @Override
    public String toString() {
        StringBuilder b = new StringBuilder("{");
        append(root, b, new boolean[]{true});
        return b.append('}').toString();
    }

    private void append(Node n, StringBuilder b, boolean[] first) {
        if (n == null) return;
        append(n.left, b, first);
        if (!first[0]) b.append(", ");
        first[0] = false;
        b.append(n.key).append('=').append(n.value);
        append(n.right, b, first);
    }

    private void collect(Node n, List<Integer> out) {
        if (n != null) {
            collect(n.left, out);
            out.add(n.key);
            collect(n.right, out);
        }
    }

    private Iterator<Integer> keys() {
        List<Integer> a = new ArrayList<>(size);
        collect(root, a);
        return a.iterator();
    }

    @Override
    public void putAll(Map m) {
        for (Object x : m.entrySet()) {
            Entry e = (Entry) x;
            put(e.getKey(), e.getValue());
        }
    }

    @Override
    public Set keySet() {
        return new AbstractSet() {
            public int size() {
                return MyRbMap.this.size;
            }

            public Iterator iterator() {
                return keys();
            }
        };
    }

    @Override
    public Collection values() {
        return new AbstractCollection() {
            public int size() {
                return MyRbMap.this.size;
            }

            public Iterator iterator() {
                Iterator it = keys();
                return new Iterator() {
                    public boolean hasNext() {
                        return it.hasNext();
                    }

                    public Object next() {
                        return get(it.next());
                    }
                };
            }
        };
    }

    @Override
    public Set entrySet() {
        return new AbstractSet() {
            public int size() {
                return MyRbMap.this.size;
            }

            public Iterator iterator() {
                Iterator<Integer> it = keys();
                return new Iterator() {
                    public boolean hasNext() {
                        return it.hasNext();
                    }

                    public Object next() {
                        Integer k = it.next();
                        return new AbstractMap.SimpleEntry(k, get(k));
                    }
                };
            }
        };
    }

    @Override
    public Comparator comparator() {
        return null;
    }

    @Override
    public Object firstKey() {
        if (root == null) throw new NoSuchElementException();
        return minimum(root).key;
    }

    @Override
    public Object lastKey() {
        if (root == null) throw new NoSuchElementException();
        Node n = root;
        while (n.right != null) n = n.right;
        return n.key;
    }

    @Override
    public SortedMap headMap(Object to) {
        MyRbMap out = new MyRbMap();
        copy(root, out, null, (Integer) to);
        return out;
    }

    @Override
    public SortedMap tailMap(Object from) {
        MyRbMap out = new MyRbMap();
        copy(root, out, (Integer) from, null);
        return out;
    }

    @Override
    public SortedMap subMap(Object from, Object to) {
        MyRbMap out = new MyRbMap();
        copy(root, out, (Integer) from, (Integer) to);
        return out;
    }

    private void copy(Node n, MyRbMap out, Integer min, Integer max) {
        if (n == null) return;
        if (min == null || n.key >= min) copy(n.left, out, min, max);
        if ((min == null || n.key >= min) && (max == null || n.key < max)) out.put(n.key, n.value);
        if (max == null || n.key < max) copy(n.right, out, min, max);
    }
}
