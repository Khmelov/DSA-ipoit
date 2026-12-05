package by.it.group510971.bruyevich.lesson12;

import java.util.*;

@SuppressWarnings({"rawtypes", "unchecked"})
public class MyAvlMap implements Map {
    private static class Node {
        int key, height = 1;
        String value;
        Node left, right;

        Node(int k, String v) {
            key = k;
            value = v;
        }
    }

    private Node root;
    private int size;

    private int h(Node n) {
        return n == null ? 0 : n.height;
    }

    private void fix(Node n) {
        n.height = 1 + Math.max(h(n.left), h(n.right));
    }

    private Node right(Node y) {
        Node x = y.left, t = x.right;
        x.right = y;
        y.left = t;
        fix(y);
        fix(x);
        return x;
    }

    private Node left(Node x) {
        Node y = x.right, t = y.left;
        y.left = x;
        x.right = t;
        fix(x);
        fix(y);
        return y;
    }

    private Node balance(Node n) {
        if (n == null) return null;
        fix(n);
        if (h(n.left) - h(n.right) > 1) {
            if (h(n.left.left) < h(n.left.right)) n.left = left(n.left);
            return right(n);
        }
        if (h(n.right) - h(n.left) > 1) {
            if (h(n.right.right) < h(n.right.left)) n.right = right(n.right);
            return left(n);
        }
        return n;
    }

    private Node find(Node n, int k) {
        while (n != null) {
            if (k == n.key) return n;
            n = k < n.key ? n.left : n.right;
        }
        return null;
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

    @Override
    public Object put(Object key, Object value) {
        Integer k = (Integer) Objects.requireNonNull(key);
        String v = (String) value;
        Node old = find(root, k);
        String prev = old == null ? null : old.value;
        if (old == null) size++;
        root = insert(root, k, v);
        return prev;
    }

    private Node insert(Node n, int k, String v) {
        if (n == null) return new Node(k, v);
        if (k < n.key) n.left = insert(n.left, k, v);
        else if (k > n.key) n.right = insert(n.right, k, v);
        else n.value = v;
        return balance(n);
    }

    @Override
    public Object remove(Object key) {
        if (!(key instanceof Integer k)) return null;
        Node old = find(root, k);
        if (old == null) return null;
        String val = old.value;
        root = delete(root, k);
        size--;
        return val;
    }

    private Node min(Node n) {
        return n.left == null ? n : min(n.left);
    }

    private Node delete(Node n, int k) {
        if (n == null) return null;
        if (k < n.key) n.left = delete(n.left, k);
        else if (k > n.key) n.right = delete(n.right, k);
        else {
            Node l = n.left, r = n.right;
            if (r == null) return l;
            Node m = min(r);
            m.right = deleteMin(r);
            m.left = l;
            n = m;
        }
        return balance(n);
    }

    private Node deleteMin(Node n) {
        if (n.left == null) return n.right;
        n.left = deleteMin(n.left);
        return balance(n);
    }

    @Override
    public Object get(Object k) {
        return k instanceof Integer i && find(root, i) != null ? find(root, i).value : null;
    }

    @Override
    public boolean containsKey(Object k) {
        return k instanceof Integer i && find(root, i) != null;
    }

    @Override
    public boolean containsValue(Object v) {
        for (Object x : values()) if (Objects.equals(x, v)) return true;
        return false;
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
    public void putAll(Map m) {
        for (Object item : m.entrySet()) {
            Entry e = (Entry) item;
            put(e.getKey(), e.getValue());
        }
    }

    @Override
    public Set keySet() {
        return new AbstractSet() {
            public int size() {
                return MyAvlMap.this.size;
            }

            public Iterator iterator() {
                return keyIterator();
            }
        };
    }

    @Override
    public Collection values() {
        return new AbstractCollection() {
            public int size() {
                return MyAvlMap.this.size;
            }

            public Iterator iterator() {
                Iterator<Integer> i = keyIterator();
                return new Iterator() {
                    public boolean hasNext() {
                        return i.hasNext();
                    }

                    public Object next() {
                        return get(i.next());
                    }
                };
            }
        };
    }

    @Override
    public Set entrySet() {
        return new AbstractSet() {
            public int size() {
                return MyAvlMap.this.size;
            }

            public Iterator iterator() {
                Iterator<Integer> i = keyIterator();
                return new Iterator() {
                    public boolean hasNext() {
                        return i.hasNext();
                    }

                    public Object next() {
                        Integer k = i.next();
                        return new AbstractMap.SimpleEntry<>(k, get(k));
                    }
                };
            }
        };
    }

    private Iterator<Integer> keyIterator() {
        List<Integer> keys = new ArrayList<>();
        collect(root, keys);
        return keys.iterator();
    }

    private void collect(Node n, List<Integer> out) {
        if (n != null) {
            collect(n.left, out);
            out.add(n.key);
            collect(n.right, out);
        }
    }
}
