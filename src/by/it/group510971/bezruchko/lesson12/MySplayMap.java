package by.it.group510971.bezruchko.lesson12;

import java.util.Collection;
import java.util.Comparator;
import java.util.Map;
import java.util.NavigableMap;
import java.util.NavigableSet;
import java.util.NoSuchElementException;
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

    private Node root = null;
    private int size = 0;

    /////////////////////////////////////////////////////////////////////////
    //////               Вспомогательные методы splay-дерева           ///////
    /////////////////////////////////////////////////////////////////////////

    private void rotate(Node x) {
        Node p = x.parent;
        Node g = p.parent;

        if (x == p.left) {
            // правый поворот
            p.left = x.right;
            if (x.right != null) x.right.parent = p;
            x.right = p;
        } else {
            // левый поворот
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
                // zig
                rotate(x);
            } else if ((x == p.left) == (p == g.left)) {
                // zig-zig
                rotate(p);
                rotate(x);
            } else {
                // zig-zag
                rotate(x);
                rotate(x);
            }
        }
        root = x;
    }

    // Поиск с последующим splay найденного (или последнего посещённого) узла
    private Node find(Integer key) {
        Node cur = root;
        Node last = null;

        while (cur != null) {
            last = cur;
            int cmp = key.compareTo(cur.key);
            if (cmp < 0) {
                cur = cur.left;
            } else if (cmp > 0) {
                cur = cur.right;
            } else {
                splay(cur);
                return cur;
            }
        }

        if (last != null) {
            splay(last);
        }
        return null;
    }

    /////////////////////////////////////////////////////////////////////////
    //////               Обязательные к реализации методы             ///////
    /////////////////////////////////////////////////////////////////////////

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("{");
        boolean[] first = {true};
        inorder(root, sb, first);
        sb.append("}");
        return sb.toString();
    }

    private void inorder(Node node, StringBuilder sb, boolean[] first) {
        if (node == null) {
            return;
        }
        inorder(node.left, sb, first);
        if (!first[0]) {
            sb.append(", ");
        }
        sb.append(node.key).append("=").append(node.value);
        first[0] = false;
        inorder(node.right, sb, first);
    }

    @Override
    public String put(Integer key, String value) {
        if (key == null) {
            throw new NullPointerException();
        }

        if (root == null) {
            root = new Node(key, value);
            size++;
            return null;
        }

        Node cur = root;
        while (true) {
            int cmp = key.compareTo(cur.key);

            if (cmp < 0) {
                if (cur.left == null) {
                    Node n = new Node(key, value);
                    cur.left = n;
                    n.parent = cur;
                    size++;
                    splay(n);
                    return null;
                }
                cur = cur.left;
            } else if (cmp > 0) {
                if (cur.right == null) {
                    Node n = new Node(key, value);
                    cur.right = n;
                    n.parent = cur;
                    size++;
                    splay(n);
                    return null;
                }
                cur = cur.right;
            } else {
                String old = cur.value;
                cur.value = value;
                splay(cur);
                return old;
            }
        }
    }

    @Override
    public String remove(Object key) {
        if (!(key instanceof Integer)) {
            return null;
        }

        Node n = find((Integer) key);
        if (n == null) {
            return null;
        }
        // после find n — корень дерева

        String old = n.value;
        Node left = n.left;
        Node right = n.right;

        if (left == null) {
            root = right;
            if (right != null) right.parent = null;
        } else {
            left.parent = null;
            Node max = left;
            while (max.right != null) {
                max = max.right;
            }
            root = left;
            splay(max);           // max становится корнем левого поддерева
            root.right = right;
            if (right != null) right.parent = root;
        }

        size--;
        n.left = null;
        n.right = null;
        n.parent = null;
        return old;
    }

    @Override
    public String get(Object key) {
        if (!(key instanceof Integer)) {
            return null;
        }
        Node n = find((Integer) key);
        return n == null ? null : n.value;
    }

    @Override
    public boolean containsKey(Object key) {
        if (!(key instanceof Integer)) {
            return false;
        }
        return find((Integer) key) != null;
    }

    @Override
    public boolean containsValue(Object value) {
        return containsValueHelper(root, value);
    }

    private boolean containsValueHelper(Node node, Object value) {
        if (node == null) {
            return false;
        }
        if (value == null ? node.value == null : value.equals(node.value)) {
            return true;
        }
        return containsValueHelper(node.left, value) || containsValueHelper(node.right, value);
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public void clear() {
        root = null;
        size = 0;
    }

    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    /////////////////////////////////////////////////////////////////////////
    //////               Методы SortedMap                             ///////
    /////////////////////////////////////////////////////////////////////////

    @Override
    public Comparator<? super Integer> comparator() {
        return null;
    }

    @Override
    public SortedMap<Integer, String> subMap(Integer fromKey, Integer toKey) {
        MySplayMap result = new MySplayMap();
        subMapHelper(root, fromKey, toKey, result);
        return result;
    }

    private void subMapHelper(Node node, Integer fromKey, Integer toKey, MySplayMap result) {
        if (node == null) {
            return;
        }
        int cmpFrom = node.key.compareTo(fromKey);
        int cmpTo = node.key.compareTo(toKey);

        if (cmpFrom >= 0 && cmpTo < 0) {
            subMapHelper(node.left, fromKey, toKey, result);
            result.put(node.key, node.value);
            subMapHelper(node.right, fromKey, toKey, result);
        } else if (cmpFrom < 0) {
            subMapHelper(node.right, fromKey, toKey, result);
        } else {
            subMapHelper(node.left, fromKey, toKey, result);
        }
    }

    @Override
    public SortedMap<Integer, String> headMap(Integer toKey) {
        MySplayMap result = new MySplayMap();
        headMapHelper(root, toKey, result);
        return result;
    }

    private void headMapHelper(Node node, Integer toKey, MySplayMap result) {
        if (node == null) {
            return;
        }
        if (node.key.compareTo(toKey) < 0) {
            headMapHelper(node.left, toKey, result);
            result.put(node.key, node.value);
            headMapHelper(node.right, toKey, result);
        } else {
            headMapHelper(node.left, toKey, result);
        }
    }

    @Override
    public SortedMap<Integer, String> tailMap(Integer fromKey) {
        MySplayMap result = new MySplayMap();
        tailMapHelper(root, fromKey, result);
        return result;
    }

    private void tailMapHelper(Node node, Integer fromKey, MySplayMap result) {
        if (node == null) {
            return;
        }
        if (node.key.compareTo(fromKey) >= 0) {
            tailMapHelper(node.left, fromKey, result);
            result.put(node.key, node.value);
            tailMapHelper(node.right, fromKey, result);
        } else {
            tailMapHelper(node.right, fromKey, result);
        }
    }

    @Override
    public Integer firstKey() {
        if (root == null) {
            throw new NoSuchElementException();
        }
        Node cur = root;
        while (cur.left != null) {
            cur = cur.left;
        }
        splay(cur);
        return cur.key;
    }

    @Override
    public Integer lastKey() {
        if (root == null) {
            throw new NoSuchElementException();
        }
        Node cur = root;
        while (cur.right != null) {
            cur = cur.right;
        }
        splay(cur);
        return cur.key;
    }

    /////////////////////////////////////////////////////////////////////////
    //////               Методы NavigableMap                          ///////
    /////////////////////////////////////////////////////////////////////////

    @Override
    public Integer lowerKey(Integer key) {
        Node cur = root;
        Node candidate = null;
        Node last = null;

        while (cur != null) {
            last = cur;
            if (cur.key.compareTo(key) < 0) {
                candidate = cur;
                cur = cur.right;
            } else {
                cur = cur.left;
            }
        }

        if (last != null) {
            splay(last);
        }
        return candidate == null ? null : candidate.key;
    }

    @Override
    public Integer floorKey(Integer key) {
        Node cur = root;
        Node candidate = null;
        Node last = null;

        while (cur != null) {
            last = cur;
            if (cur.key.compareTo(key) <= 0) {
                candidate = cur;
                cur = cur.right;
            } else {
                cur = cur.left;
            }
        }

        if (last != null) {
            splay(last);
        }
        return candidate == null ? null : candidate.key;
    }

    @Override
    public Integer ceilingKey(Integer key) {
        Node cur = root;
        Node candidate = null;
        Node last = null;

        while (cur != null) {
            last = cur;
            if (cur.key.compareTo(key) >= 0) {
                candidate = cur;
                cur = cur.left;
            } else {
                cur = cur.right;
            }
        }

        if (last != null) {
            splay(last);
        }
        return candidate == null ? null : candidate.key;
    }

    @Override
    public Integer higherKey(Integer key) {
        Node cur = root;
        Node candidate = null;
        Node last = null;

        while (cur != null) {
            last = cur;
            if (cur.key.compareTo(key) > 0) {
                candidate = cur;
                cur = cur.left;
            } else {
                cur = cur.right;
            }
        }

        if (last != null) {
            splay(last);
        }
        return candidate == null ? null : candidate.key;
    }

    // ---- Остальные методы NavigableMap — заглушки ----

    @Override
    public Map.Entry<Integer, String> lowerEntry(Integer key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Map.Entry<Integer, String> floorEntry(Integer key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Map.Entry<Integer, String> ceilingEntry(Integer key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Map.Entry<Integer, String> higherEntry(Integer key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Map.Entry<Integer, String> firstEntry() {
        throw new UnsupportedOperationException();
    }

    @Override
    public Map.Entry<Integer, String> lastEntry() {
        throw new UnsupportedOperationException();
    }

    @Override
    public Map.Entry<Integer, String> pollFirstEntry() {
        throw new UnsupportedOperationException();
    }

    @Override
    public Map.Entry<Integer, String> pollLastEntry() {
        throw new UnsupportedOperationException();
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
    public NavigableMap<Integer, String> subMap(Integer fromKey, boolean fromInclusive, Integer toKey, boolean toInclusive) {
        throw new UnsupportedOperationException();
    }

    @Override
    public NavigableMap<Integer, String> headMap(Integer toKey, boolean inclusive) {
        throw new UnsupportedOperationException();
    }

    @Override
    public NavigableMap<Integer, String> tailMap(Integer fromKey, boolean inclusive) {
        throw new UnsupportedOperationException();
    }

    /////////////////////////////////////////////////////////////////////////
    //////               Остальные методы интерфейса Map              ///////
    /////////////////////////////////////////////////////////////////////////

    @Override
    public void putAll(Map<? extends Integer, ? extends String> m) {
        for (Map.Entry<? extends Integer, ? extends String> e : m.entrySet()) {
            put(e.getKey(), e.getValue());
        }
    }

    @Override
    public Set<Integer> keySet() {
        throw new UnsupportedOperationException();
    }

    @Override
    public Collection<String> values() {
        throw new UnsupportedOperationException();
    }

    @Override
    public Set<Map.Entry<Integer, String>> entrySet() {
        throw new UnsupportedOperationException();
    }

}