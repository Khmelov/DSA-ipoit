package by.it.group510971.petuk.lesson12;

import java.util.Collection;
import java.util.Map;
import java.util.Set;

public class MyAvlMap implements Map<Integer, String> {

    private static class Node {
        Integer key;
        String value;
        Node left, right;
        int height;

        Node(Integer key, String value) {
            this.key = key;
            this.value = value;
            this.height = 1;
        }
    }

    private Node root;
    private int size;

    private int height(Node n) { return n == null ? 0 : n.height; }

    private void updateHeight(Node n) {
        n.height = 1 + Math.max(height(n.left), height(n.right));
    }

    private int balance(Node n) {
        return n == null ? 0 : height(n.left) - height(n.right);
    }

    private Node rotateRight(Node y) {
        Node x = y.left;
        Node t = x.right;
        x.right = y;
        y.left = t;
        updateHeight(y);
        updateHeight(x);
        return x;
    }

    private Node rotateLeft(Node x) {
        Node y = x.right;
        Node t = y.left;
        y.left = x;
        x.right = t;
        updateHeight(x);
        updateHeight(y);
        return y;
    }

    private Node rebalance(Node n) {
        updateHeight(n);
        int b = balance(n);
        if (b > 1) {
            if (balance(n.left) < 0) n.left = rotateLeft(n.left);
            return rotateRight(n);
        }
        if (b < -1) {
            if (balance(n.right) > 0) n.right = rotateRight(n.right);
            return rotateLeft(n);
        }
        return n;
    }

    private Node insert(Node n, Integer key, String value) {
        if (n == null) {
            size++;
            return new Node(key, value);
        }
        if (key.compareTo(n.key) < 0) n.left = insert(n.left, key, value);
        else if (key.compareTo(n.key) > 0) n.right = insert(n.right, key, value);
        else {
            n.value = value;
            return n;
        }
        return rebalance(n);
    }

    private Node min(Node n) {
        while (n.left != null) n = n.left;
        return n;
    }

    private Node delete(Node n, Integer key) {
        if (n == null) return null;
        int cmp = key.compareTo(n.key);
        if (cmp < 0) n.left = delete(n.left, key);
        else if (cmp > 0) n.right = delete(n.right, key);
        else {
            if (n.left == null || n.right == null) {
                n = (n.left != null) ? n.left : n.right;
                size--;
            } else {
                Node succ = min(n.right);
                n.key = succ.key;
                n.value = succ.value;
                n.right = delete(n.right, succ.key);
            }
        }
        return n == null ? null : rebalance(n);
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
    public String put(Integer key, String value) {
        Node n = find(key);
        if (n != null) {
            String old = n.value;
            n.value = value;
            return old;
        }
        root = insert(root, key, value);
        return null;
    }

    @Override
    public String remove(Object key) {
        Node n = find((Integer) key);
        if (n == null) return null;
        String old = n.value;
        root = delete(root, (Integer) key);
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

    @Override public void putAll(Map<? extends Integer, ? extends String> m) { }
    @Override public Set<Integer> keySet() { return null; }
    @Override public Collection<String> values() { return null; }
    @Override public Set<Entry<Integer, String>> entrySet() { return null; }
}