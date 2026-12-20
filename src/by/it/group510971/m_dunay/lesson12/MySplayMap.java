package by.it.group510971.m_dunay.lesson12;

import java.util.*;

public class MySplayMap implements NavigableMap<Integer, String> {
    private class Node {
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

    private void rotate(Node x) {
        Node p = x.parent;
        Node g = p.parent;
        if (x == p.left) {
            p.left = x.right;
            if (x.right != null) x.right.parent = p;
            x.right = p;
        } else {
            p.right = x.left;
            if (x.left != null) x.left.parent = p;
            x.left = p;
        }
        p.parent = x;
        x.parent = g;
        if (g != null) {
            if (g.left == p) g.left = x;
            else g.right = x;
        } else {
            root = x;
        }
    }

    private void splay(Node x) {
        while (x.parent != null) {
            Node p = x.parent;
            Node g = p.parent;
            if (g == null) {
                rotate(x);
            } else if ((x == p.left) == (p == g.left)) {
                rotate(p);
                rotate(x);
            } else {
                rotate(x);
                rotate(x);
            }
        }
    }

    private Node findNode(Integer key) {
        Node cur = root;
        Node last = null;
        while (cur != null) {
            last = cur;
            int cmp = key.compareTo(cur.key);
            if (cmp == 0) {
                splay(cur);
                return cur;
            }
            cur = cmp < 0 ? cur.left : cur.right;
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
        Node last = null;
        while (cur != null) {
            last = cur;
            int cmp = key.compareTo(cur.key);
            if (cmp == 0) {
                String old = cur.value;
                cur.value = value;
                splay(cur);
                return old;
            }
            cur = cmp < 0 ? cur.left : cur.right;
        }
        splay(last);
        Node n = new Node(key, value);
        if (key.compareTo(last.key) < 0) {
            n.left = last.left;
            if (n.left != null) n.left.parent = n;
            last.left = null;
            n.right = last;
            last.parent = n;
        } else {
            n.right = last.right;
            if (n.right != null) n.right.parent = n;
            last.right = null;
            n.left = last;
            last.parent = n;
        }
        root = n;
        size++;
        return null;
    }

    @Override
    public String get(Object key) {
        if (!(key instanceof Integer)) return null;
        Node n = findNode((Integer) key);
        return n == null ? null : n.value;
    }

    @Override
    public String remove(Object key) {
        if (!(key instanceof Integer)) return null;
        Node n = findNode((Integer) key);
        if (n == null) return null;
        String old = n.value;
        if (n.left == null) {
            root = n.right;
            if (root != null) root.parent = null;
        } else {
            Node L = n.left;
            L.parent = null;
            Node R = n.right;
            if (R != null) R.parent = null;
            root = L;
            Node maxL = L;
            while (maxL.right != null) maxL = maxL.right;
            splay(maxL);
            maxL.right = R;
            if (R != null) R.parent = maxL;
        }
        size--;
        return old;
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
        Node cur = root;
        while (cur.left != null) cur = cur.left;
        return cur.key;
    }

    @Override
    public Integer lastKey() {
        if (root == null) throw new NoSuchElementException();
        Node cur = root;
        while (cur.right != null) cur = cur.right;
        return cur.key;
    }

    @Override
    public Integer lowerKey(Integer key) {
        Node cur = root;
        Integer result = null;
        while (cur != null) {
            if (cur.key.compareTo(key) < 0) {
                result = cur.key;
                cur = cur.right;
            } else {
                cur = cur.left;
            }
        }
        return result;
    }

    @Override
    public Integer floorKey(Integer key) {
        Node cur = root;
        Integer result = null;
        while (cur != null) {
            if (cur.key.compareTo(key) <= 0) {
                result = cur.key;
                cur = cur.right;
            } else {
                cur = cur.left;
            }
        }
        return result;
    }

    @Override
    public Integer ceilingKey(Integer key) {
        Node cur = root;
        Integer result = null;
        while (cur != null) {
            if (cur.key.compareTo(key) >= 0) {
                result = cur.key;
                cur = cur.left;
            } else {
                cur = cur.right;
            }
        }
        return result;
    }

    @Override
    public Integer higherKey(Integer key) {
        Node cur = root;
        Integer result = null;
        while (cur != null) {
            if (cur.key.compareTo(key) > 0) {
                result = cur.key;
                cur = cur.left;
            } else {
                cur = cur.right;
            }
        }
        return result;
    }

    @Override
    public SortedMap<Integer, String> headMap(Integer toKey) {
        MySplayMap result = new MySplayMap();
        collectRange(root, null, false, toKey, false, result);
        return result;
    }

    @Override
    public SortedMap<Integer, String> tailMap(Integer fromKey) {
        MySplayMap result = new MySplayMap();
        collectRange(root, fromKey, true, null, false, result);
        return result;
    }

    @Override
    public SortedMap<Integer, String> subMap(Integer fromKey, Integer toKey) {
        MySplayMap result = new MySplayMap();
        collectRange(root, fromKey, true, toKey, false, result);
        return result;
    }

    @Override
    public NavigableMap<Integer, String> headMap(Integer toKey, boolean inclusive) {
        MySplayMap result = new MySplayMap();
        collectRange(root, null, false, toKey, inclusive, result);
        return result;
    }

    @Override
    public NavigableMap<Integer, String> tailMap(Integer fromKey, boolean inclusive) {
        MySplayMap result = new MySplayMap();
        collectRange(root, fromKey, inclusive, null, false, result);
        return result;
    }

    @Override
    public NavigableMap<Integer, String> subMap(Integer fromKey, boolean fromInc, Integer toKey, boolean toInc) {
        MySplayMap result = new MySplayMap();
        collectRange(root, fromKey, fromInc, toKey, toInc, result);
        return result;
    }

    private void collectRange(Node node, Integer from, boolean fromInc, Integer to, boolean toInc, MySplayMap result) {
        if (node == null) return;
        collectRange(node.left, from, fromInc, to, toInc, result);
        boolean okFrom = (from == null) || (fromInc ? node.key.compareTo(from) >= 0 : node.key.compareTo(from) > 0);
        boolean okTo = (to == null) || (toInc ? node.key.compareTo(to) <= 0 : node.key.compareTo(to) < 0);
        if (okFrom && okTo) result.put(node.key, node.value);
        collectRange(node.right, from, fromInc, to, toInc, result);
    }

    @Override
    public Comparator<? super Integer> comparator() { return null; }

    @Override
    public Map.Entry<Integer, String> lowerEntry(Integer key) {
        Integer k = lowerKey(key);
        return k == null ? null : entryFor(k);
    }

    @Override
    public Map.Entry<Integer, String> floorEntry(Integer key) {
        Integer k = floorKey(key);
        return k == null ? null : entryFor(k);
    }

    @Override
    public Map.Entry<Integer, String> ceilingEntry(Integer key) {
        Integer k = ceilingKey(key);
        return k == null ? null : entryFor(k);
    }

    @Override
    public Map.Entry<Integer, String> higherEntry(Integer key) {
        Integer k = higherKey(key);
        return k == null ? null : entryFor(k);
    }

    @Override
    public Map.Entry<Integer, String> firstEntry() {
        if (root == null) return null;
        Node cur = root;
        while (cur.left != null) cur = cur.left;
        final Node fn = cur;
        return new Map.Entry<Integer, String>() {
            public Integer getKey() { return fn.key; }
            public String getValue() { return fn.value; }
            public String setValue(String v) { String o = fn.value; fn.value = v; return o; }
        };
    }

    @Override
    public Map.Entry<Integer, String> lastEntry() {
        if (root == null) return null;
        Node cur = root;
        while (cur.right != null) cur = cur.right;
        final Node fn = cur;
        return new Map.Entry<Integer, String>() {
            public Integer getKey() { return fn.key; }
            public String getValue() { return fn.value; }
            public String setValue(String v) { String o = fn.value; fn.value = v; return o; }
        };
    }

    @Override
    public Map.Entry<Integer, String> pollFirstEntry() {
        if (root == null) return null;
        final Integer k = firstKey();
        final String v = get(k);
        remove(k);
        return new Map.Entry<Integer, String>() {
            public Integer getKey() { return k; }
            public String getValue() { return v; }
            public String setValue(String val) { throw new UnsupportedOperationException(); }
        };
    }

    @Override
    public Map.Entry<Integer, String> pollLastEntry() {
        if (root == null) return null;
        final Integer k = lastKey();
        final String v = get(k);
        remove(k);
        return new Map.Entry<Integer, String>() {
            public Integer getKey() { return k; }
            public String getValue() { return v; }
            public String setValue(String val) { throw new UnsupportedOperationException(); }
        };
    }

    private Map.Entry<Integer, String> entryFor(Integer k) {
        Node n = findNode(k);
        if (n == null) return null;
        final Node fn = n;
        return new Map.Entry<Integer, String>() {
            public Integer getKey() { return fn.key; }
            public String getValue() { return fn.value; }
            public String setValue(String v) { String o = fn.value; fn.value = v; return o; }
        };
    }

    @Override
    public NavigableMap<Integer, String> descendingMap() {
        throw new UnsupportedOperationException();
    }

    @Override
    public NavigableSet<Integer> navigableKeySet() {
        throw new UnsupportedOperationException();
    }

    @Override
    public NavigableSet<Integer> descendingKeySet() {
        throw new UnsupportedOperationException();
    }

    @Override
    public Set<Integer> keySet() {
        return new AbstractSet<Integer>() {
            public Iterator<Integer> iterator() {
                final Node[] arr = collectNodes();
                return new Iterator<Integer>() {
                    int i = 0;
                    public boolean hasNext() { return i < arr.length; }
                    public Integer next() { return arr[i++].key; }
                };
            }
            public int size() { return MySplayMap.this.size; }
        };
    }

    @Override
    public Collection<String> values() {
        return new AbstractCollection<String>() {
            public Iterator<String> iterator() {
                final Node[] arr = collectNodes();
                return new Iterator<String>() {
                    int i = 0;
                    public boolean hasNext() { return i < arr.length; }
                    public String next() { return arr[i++].value; }
                };
            }
            public int size() { return MySplayMap.this.size; }
        };
    }

    @Override
    public Set<Map.Entry<Integer, String>> entrySet() {
        return new AbstractSet<Map.Entry<Integer, String>>() {
            public Iterator<Map.Entry<Integer, String>> iterator() {
                final Node[] arr = collectNodes();
                return new Iterator<Map.Entry<Integer, String>>() {
                    int i = 0;
                    public boolean hasNext() { return i < arr.length; }
                    public Map.Entry<Integer, String> next() {
                        final Node n = arr[i++];
                        return new Map.Entry<Integer, String>() {
                            public Integer getKey() { return n.key; }
                            public String getValue() { return n.value; }
                            public String setValue(String v) { String o = n.value; n.value = v; return o; }
                        };
                    }
                };
            }
            public int size() { return MySplayMap.this.size; }
        };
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
