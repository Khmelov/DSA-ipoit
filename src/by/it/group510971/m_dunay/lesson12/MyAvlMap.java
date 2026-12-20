package by.it.group510971.m_dunay.lesson12;

import java.util.AbstractCollection;
import java.util.AbstractSet;
import java.util.Collection;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;

public class MyAvlMap implements Map<Integer, String> {
    private class Node {
        Integer key;
        String value;
        Node left;
        Node right;
        int height;

        Node(Integer key, String value) {
            this.key = key;
            this.value = value;
            this.height = 1;
        }
    }

    private Node root;
    private int size;
    private String oldValue;

    private int height(Node n) {
        return n == null ? 0 : n.height;
    }

    private void updateHeight(Node n) {
        int hl = height(n.left);
        int hr = height(n.right);
        n.height = 1 + (hl > hr ? hl : hr);
    }

    private int balance(Node n) {
        return height(n.left) - height(n.right);
    }

    private Node rotateRight(Node y) {
        Node x = y.left;
        y.left = x.right;
        x.right = y;
        updateHeight(y);
        updateHeight(x);
        return x;
    }

    private Node rotateLeft(Node x) {
        Node y = x.right;
        x.right = y.left;
        y.left = x;
        updateHeight(x);
        updateHeight(y);
        return y;
    }

    private Node insert(Node node, Integer key, String value) {
        if (node == null) {
            size++;
            return new Node(key, value);
        }
        int cmp = key.compareTo(node.key);
        if (cmp < 0) {
            node.left = insert(node.left, key, value);
        } else if (cmp > 0) {
            node.right = insert(node.right, key, value);
        } else {
            oldValue = node.value;
            node.value = value;
            return node;
        }
        updateHeight(node);
        int b = balance(node);
        if (b > 1 && key.compareTo(node.left.key) < 0) {
            return rotateRight(node);
        }
        if (b < -1 && key.compareTo(node.right.key) > 0) {
            return rotateLeft(node);
        }
        if (b > 1 && key.compareTo(node.left.key) > 0) {
            node.left = rotateLeft(node.left);
            return rotateRight(node);
        }
        if (b < -1 && key.compareTo(node.right.key) < 0) {
            node.right = rotateRight(node.right);
            return rotateLeft(node);
        }
        return node;
    }

    private Node minValue(Node n) {
        while (n.left != null) n = n.left;
        return n;
    }

    private Node delete(Node node, Integer key) {
        if (node == null) return null;
        int cmp = key.compareTo(node.key);
        if (cmp < 0) {
            node.left = delete(node.left, key);
        } else if (cmp > 0) {
            node.right = delete(node.right, key);
        } else {
            if (node.left == null || node.right == null) {
                node = (node.left != null) ? node.left : node.right;
                size--;
            } else {
                Node successor = minValue(node.right);
                node.key = successor.key;
                node.value = successor.value;
                node.right = delete(node.right, successor.key);
            }
        }
        if (node == null) return null;
        updateHeight(node);
        int b = balance(node);
        if (b > 1 && balance(node.left) >= 0) return rotateRight(node);
        if (b > 1 && balance(node.left) < 0) {
            node.left = rotateLeft(node.left);
            return rotateRight(node);
        }
        if (b < -1 && balance(node.right) <= 0) return rotateLeft(node);
        if (b < -1 && balance(node.right) > 0) {
            node.right = rotateRight(node.right);
            return rotateLeft(node);
        }
        return node;
    }

    @Override
    public String put(Integer key, String value) {
        oldValue = null;
        root = insert(root, key, value);
        return oldValue;
    }

    @Override
    public String get(Object key) {
        if (!(key instanceof Integer)) return null;
        Integer k = (Integer) key;
        Node cur = root;
        while (cur != null) {
            int cmp = k.compareTo(cur.key);
            if (cmp == 0) return cur.value;
            cur = cmp < 0 ? cur.left : cur.right;
        }
        return null;
    }

    @Override
    public boolean containsKey(Object key) {
        if (!(key instanceof Integer)) return false;
        Integer k = (Integer) key;
        Node cur = root;
        while (cur != null) {
            int cmp = k.compareTo(cur.key);
            if (cmp == 0) return true;
            cur = cmp < 0 ? cur.left : cur.right;
        }
        return false;
    }

    @Override
    public String remove(Object key) {
        if (!(key instanceof Integer)) return null;
        Integer k = (Integer) key;
        if (!containsKey(k)) return null;
        String old = get(k);
        root = delete(root, k);
        return old;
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
        if (size == 0) return "{}";
        StringBuilder sb = new StringBuilder("{");
        buildString(root, sb);
        sb.append("}");
        return sb.toString();
    }

    private void buildString(Node node, StringBuilder sb) {
        if (node == null) return;
        buildString(node.left, sb);
        if (sb.length() > 1) sb.append(", ");
        sb.append(node.key).append("=").append(node.value);
        buildString(node.right, sb);
    }

    @Override
    public boolean containsValue(Object value) {
        return containsValue(root, value);
    }

    private boolean containsValue(Node node, Object value) {
        if (node == null) return false;
        if (value == null ? node.value == null : value.equals(node.value)) return true;
        return containsValue(node.left, value) || containsValue(node.right, value);
    }

    @Override
    public void putAll(Map<? extends Integer, ? extends String> m) {
        for (Map.Entry<? extends Integer, ? extends String> e : m.entrySet()) {
            put(e.getKey(), e.getValue());
        }
    }

    private Node[] nodesInOrder() {
        Node[] arr = new Node[size];
        fillInOrder(root, arr, 0);
        return arr;
    }

    private int fillInOrder(Node node, Node[] arr, int i) {
        if (node == null) return i;
        i = fillInOrder(node.left, arr, i);
        arr[i++] = node;
        i = fillInOrder(node.right, arr, i);
        return i;
    }

    @Override
    public Set<Integer> keySet() {
        return new AbstractSet<Integer>() {
            @Override
            public Iterator<Integer> iterator() {
                final Node[] arr = nodesInOrder();
                return new Iterator<Integer>() {
                    private int i = 0;
                    @Override public boolean hasNext() { return i < arr.length; }
                    @Override public Integer next() { return arr[i++].key; }
                };
            }
            @Override
            public int size() {
                return size;
            }
        };
    }

    @Override
    public Collection<String> values() {
        return new AbstractCollection<String>() {
            @Override
            public Iterator<String> iterator() {
                final Node[] arr = nodesInOrder();
                return new Iterator<String>() {
                    private int i = 0;
                    @Override public boolean hasNext() { return i < arr.length; }
                    @Override public String next() { return arr[i++].value; }
                };
            }
            @Override
            public int size() {
                return size;
            }
        };
    }

    @Override
    public Set<Map.Entry<Integer, String>> entrySet() {
        return new AbstractSet<Map.Entry<Integer, String>>() {
            @Override
            public Iterator<Map.Entry<Integer, String>> iterator() {
                final Node[] arr = nodesInOrder();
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
                            public String setValue(String value) {
                                String old = n.value;
                                n.value = value;
                                return old;
                            }
                        };
                    }
                };
            }
            @Override
            public int size() {
                return size;
            }
        };
    }
}
