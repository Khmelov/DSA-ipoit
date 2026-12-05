package by.it.group510971.bruyevich.lesson12;

import java.util.*;

@SuppressWarnings({"rawtypes", "unchecked"})
public class MySplayMap implements NavigableMap {
    private static class Node {
        int key;
        String value;
        Node left, right;

        Node(int k, String v) {
            key = k;
            value = v;
        }
    }

    private Node root;
    private int size;

    private Node rotateRight(Node n) {
        Node x = n.left;
        n.left = x.right;
        x.right = n;
        return x;
    }

    private Node rotateLeft(Node n) {
        Node x = n.right;
        n.right = x.left;
        x.left = n;
        return x;
    }

    private Node splay(Node n, int key) {
        if (n == null || n.key == key) return n;
        if (key < n.key) {
            if (n.left == null) return n;
            if (key < n.left.key) {
                n.left.left = splay(n.left.left, key);
                n = rotateRight(n);
            } else if (key > n.left.key) {
                n.left.right = splay(n.left.right, key);
                if (n.left.right != null) n.left = rotateLeft(n.left);
            }
            return n.left == null ? n : rotateRight(n);
        }
        if (n.right == null) return n;
        if (key > n.right.key) {
            n.right.right = splay(n.right.right, key);
            n = rotateLeft(n);
        } else if (key < n.right.key) {
            n.right.left = splay(n.right.left, key);
            if (n.right.left != null) n.right = rotateRight(n.right);
        }
        return n.right == null ? n : rotateLeft(n);
    }

    @Override
    public Object put(Object key, Object value) {
        int k = (Integer) Objects.requireNonNull(key);
        String v = (String) value;
        if (root == null) {
            root = new Node(k, v);
            size = 1;
            return null;
        }
        root = splay(root, k);
        if (root.key == k) {
            String old = root.value;
            root.value = v;
            return old;
        }
        Node n = new Node(k, v);
        if (k < root.key) {
            n.right = root;
            n.left = root.left;
            root.left = null;
        } else {
            n.left = root;
            n.right = root.right;
            root.right = null;
        }
        root = n;
        size++;
        return null;
    }

    @Override
    public Object get(Object key) {
        if (!(key instanceof Integer k) || root == null) return null;
        root = splay(root, k);
        return root.key == k ? root.value : null;
    }

    @Override
    public boolean containsKey(Object key) {
        if (!(key instanceof Integer k) || root == null) return false;
        root = splay(root, k);
        return root.key == k;
    }

    @Override
    public Object remove(Object key) {
        if (!(key instanceof Integer k) || root == null) return null;
        root = splay(root, k);
        if (root.key != k) return null;
        String old = root.value;
        if (root.left == null) root = root.right;
        else {
            Node right = root.right;
            root = splay(root.left, k);
            root.right = right;
        }
        size--;
        return old;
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

    private Iterator<Integer> keyIterator() {
        List<Integer> keys = new ArrayList<>(size);
        collect(root, keys);
        return keys.iterator();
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
                return MySplayMap.this.size;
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
                return MySplayMap.this.size;
            }

            public Iterator iterator() {
                Iterator it = keyIterator();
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
                return MySplayMap.this.size;
            }

            public Iterator iterator() {
                Iterator<Integer> it = keyIterator();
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

    private Node extreme(boolean min) {
        if (root == null) throw new NoSuchElementException();
        Node n = root;
        while (min ? n.left != null : n.right != null) n = min ? n.left : n.right;
        return n;
    }

    @Override
    public Object firstKey() {
        return extreme(true).key;
    }

    @Override
    public Object lastKey() {
        return extreme(false).key;
    }

    private Node neighbor(Object key, int mode) {
        int k = (Integer) key;
        Node n = root, best = null;
        while (n != null) {
            if (mode == 0) {
                if (n.key < k) {
                    best = n;
                    n = n.right;
                } else n = n.left;
            } else if (mode == 1) {
                if (n.key <= k) {
                    best = n;
                    n = n.right;
                } else n = n.left;
            } else if (mode == 2) {
                if (n.key >= k) {
                    best = n;
                    n = n.left;
                } else n = n.right;
            } else {
                if (n.key > k) {
                    best = n;
                    n = n.left;
                } else n = n.right;
            }
        }
        return best;
    }

    private Entry asEntry(Node n) {
        return n == null ? null : new AbstractMap.SimpleImmutableEntry(n.key, n.value);
    }

    @Override
    public Object lowerKey(Object k) {
        Node n = neighbor(k, 0);
        return n == null ? null : n.key;
    }

    @Override
    public Object floorKey(Object k) {
        Node n = neighbor(k, 1);
        return n == null ? null : n.key;
    }

    @Override
    public Object ceilingKey(Object k) {
        Node n = neighbor(k, 2);
        return n == null ? null : n.key;
    }

    @Override
    public Object higherKey(Object k) {
        Node n = neighbor(k, 3);
        return n == null ? null : n.key;
    }

    @Override
    public Entry lowerEntry(Object k) {
        return asEntry(neighbor(k, 0));
    }

    @Override
    public Entry floorEntry(Object k) {
        return asEntry(neighbor(k, 1));
    }

    @Override
    public Entry ceilingEntry(Object k) {
        return asEntry(neighbor(k, 2));
    }

    @Override
    public Entry higherEntry(Object k) {
        return asEntry(neighbor(k, 3));
    }

    @Override
    public Entry firstEntry() {
        return isEmpty() ? null : asEntry(extreme(true));
    }

    @Override
    public Entry lastEntry() {
        return isEmpty() ? null : asEntry(extreme(false));
    }

    @Override
    public Entry pollFirstEntry() {
        Entry e = firstEntry();
        if (e != null) remove(e.getKey());
        return e;
    }

    @Override
    public Entry pollLastEntry() {
        Entry e = lastEntry();
        if (e != null) remove(e.getKey());
        return e;
    }

    @Override
    public SortedMap headMap(Object to) {
        return range(null, (Integer) to, false, false);
    }

    @Override
    public SortedMap tailMap(Object from) {
        return range((Integer) from, null, true, true);
    }

    @Override
    public SortedMap subMap(Object from, Object to) {
        return range((Integer) from, (Integer) to, true, false);
    }

    @Override
    public NavigableMap headMap(Object to, boolean inclusive) {
        return range(null, (Integer) to, false, inclusive);
    }

    @Override
    public NavigableMap tailMap(Object from, boolean inclusive) {
        return range((Integer) from, null, inclusive, true);
    }

    @Override
    public NavigableMap subMap(Object from, boolean fi, Object to, boolean ti) {
        return range((Integer) from, (Integer) to, fi, ti);
    }

    private MySplayMap range(Integer low, Integer high, boolean lowInc, boolean highInc) {
        MySplayMap out = new MySplayMap();
        List<Integer> keys = new ArrayList<>(size);
        collect(root, keys);
        for (int k : keys)
            if ((low == null || k > low || lowInc && k == low) && (high == null || k < high || highInc && k == high))
                out.put(k, findValue(root, k));
        return out;
    }

    private String findValue(Node n, int k) {
        while (n != null && n.key != k) n = k < n.key ? n.left : n.right;
        return n == null ? null : n.value;
    }

    @Override
    public NavigableMap descendingMap() {
        TreeMap result = new TreeMap(Collections.reverseOrder());
        result.putAll(this);
        return result;
    }

    @Override
    public NavigableSet navigableKeySet() {
        TreeSet result = new TreeSet();
        result.addAll(keySet());
        return result;
    }

    @Override
    public NavigableSet descendingKeySet() {
        return (NavigableSet) descendingMap().navigableKeySet();
    }
}
