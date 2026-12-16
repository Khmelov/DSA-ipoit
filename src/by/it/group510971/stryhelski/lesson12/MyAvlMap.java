package by.it.group510971.stryhelski.lesson12;

import java.util.*;

public class MyAvlMap implements Map<Integer, String> {
    private static class Node {
        int key;
        String value;
        Node left, right;
        int height = 1;

        Node(int key, String value) {
            this.key = key;
            this.value = value;
        }
    }

    private Node root;
    private int size;

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public void clear() {
        root = null;
        size = 0;
    }

    public boolean containsKey(Object key) {
        return find((Integer) key) != null;
    }

    public String get(Object key) {
        Node n = find((Integer) key);
        return n == null ? null : n.value;
    }

    public String put(Integer key, String value) {
        Node old = find(key);
        if (old != null) {
            String result = old.value;
            old.value = value;
            return result;
        }
        root = insert(root, key, value);
        size++;
        return null;
    }

    public String remove(Object key) {
        Node n = find((Integer) key);
        if (n == null) return null;
        String old = n.value;
        root = delete(root, (Integer) key);
        size--;
        return old;
    }

    public void putAll(Map<? extends Integer, ? extends String> m) {
        m.forEach(this::put);
    }

    public Set<Integer> keySet() {
        throw new UnsupportedOperationException();
    }

    public Collection<String> values() {
        throw new UnsupportedOperationException();
    }

    public Set<Entry<Integer, String>> entrySet() {
        throw new UnsupportedOperationException();
    }

    private Node min(Node n) {
        while (n.left != null) n = n.left;
        return n;
    }

    private boolean walk(java.util.function.Predicate<Node> visit) {
        Node[] stack = new Node[16];
        int top = 0;
        Node n = root;
        while (top > 0 || n != null) {
            while (n != null) {
                if (top == stack.length) stack = Arrays.copyOf(stack, top * 2);
                stack[top++] = n;
                n = n.left;
            }
            n = stack[--top];
            if (visit.test(n)) return true;
            n = n.right;
        }
        return false;
    }

    public boolean containsValue(Object v) {
        return walk(n -> Objects.equals(v, n.value));
    }

    public String toString() {
        StringBuilder s = new StringBuilder("{");
        walk(
                n -> {
                    if (s.length() > 1) s.append(", ");
                    s.append(n.key).append('=').append(n.value);
                    return false;
                });
        return s.append('}').toString();
    }

    private int height(Node n) {
        return n == null ? 0 : n.height;
    }

    private Node update(Node n) {
        n.height = 1 + Math.max(height(n.left), height(n.right));
        return n;
    }

    private Node left(Node n) {
        Node x = n.right;
        n.right = x.left;
        x.left = update(n);
        return update(x);
    }

    private Node right(Node n) {
        Node x = n.left;
        n.left = x.right;
        x.right = update(n);
        return update(x);
    }

    private Node balance(Node n) {
        update(n);
        if (height(n.left) > height(n.right) + 1) {
            if (height(n.left.right) > height(n.left.left)) n.left = left(n.left);
            return right(n);
        }
        if (height(n.right) > height(n.left) + 1) {
            if (height(n.right.left) > height(n.right.right)) n.right = right(n.right);
            return left(n);
        }
        return n;
    }

    private Node delete(Node n, int key) {
        if (key < n.key) n.left = delete(n.left, key);
        else if (key > n.key) n.right = delete(n.right, key);
        else {
            if (n.left == null) return n.right;
            if (n.right == null) return n.left;
            Node next = min(n.right);
            n.key = next.key;
            n.value = next.value;
            n.right = delete(n.right, n.key);
        }
        return balance(n);
    }

    private Node find(int key) {
        Node n = root;
        while (n != null && key != n.key) n = key < n.key ? n.left : n.right;
        return n;
    }

    private Node insert(Node n, int key, String value) {
        if (n == null) return new Node(key, value);
        if (key < n.key) n.left = insert(n.left, key, value);
        else n.right = insert(n.right, key, value);
        return balance(n);
    }
}
