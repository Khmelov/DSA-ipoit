package by.it.group510971.krivoshey.lesson12;

import java.util.Collection;
import java.util.Map;
import java.util.Set;

//словарь на АВЛ-дереве: высоты поддеревьев любого узла отличаются не больше чем на 1
public class MyAvlMap implements Map<Integer, String> {

    private static class Node {
        Integer key;
        String value;
        int height = 1;
        Node left;
        Node right;

        Node(Integer key, String value) {
            this.key = key;
            this.value = value;
        }
    }

    private Node root;
    private int size = 0;
    private String previous;    //прежнее значение ключа для put и remove

    /////////////////////////////////////////////////////////////////////////
    //////  Обязательные к реализации методы
    /////////////////////////////////////////////////////////////////////////

    @Override
    public String toString() {
        StringBuilder out = new StringBuilder("{");
        print(root, out);
        return out.append("}").toString();
    }

    //симметричный обход: левое поддерево, узел, правое поддерево
    private void print(Node node, StringBuilder out) {
        if (node != null) {
            print(node.left, out);
            if (out.length() > 1) {
                out.append(", ");
            }
            out.append(node.key).append("=").append(node.value);
            print(node.right, out);
        }
    }

    @Override
    public String put(Integer key, String value) {
        previous = null;
        root = insert(root, key, value);
        return previous;
    }

    @Override
    public String remove(Object key) {
        previous = null;
        root = delete(root, (Integer) key);
        return previous;
    }

    @Override
    public String get(Object key) {
        Node node = find(key);
        return node == null ? null : node.value;
    }

    @Override
    public boolean containsKey(Object key) {
        return find(key) != null;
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

    private Node find(Object key) {
        Integer wanted = (Integer) key;
        Node node = root;
        while (node != null && !wanted.equals(node.key)) {
            node = wanted.compareTo(node.key) < 0 ? node.left : node.right;
        }
        return node;
    }

    //возвращает новый корень поддерева
    private Node insert(Node node, Integer key, String value) {
        if (node == null) {
            size++;
            return new Node(key, value);
        }
        int compare = key.compareTo(node.key);
        if (compare < 0) {
            node.left = insert(node.left, key, value);
        } else if (compare > 0) {
            node.right = insert(node.right, key, value);
        } else {
            previous = node.value;
            node.value = value;
            return node;
        }
        return balance(node);
    }

    private Node delete(Node node, Integer key) {
        if (node == null) {
            return null;
        }
        int compare = key.compareTo(node.key);
        if (compare < 0) {
            node.left = delete(node.left, key);
        } else if (compare > 0) {
            node.right = delete(node.right, key);
        } else {
            previous = node.value;
            size--;
            if (node.left == null) {
                return node.right;
            }
            if (node.right == null) {
                return node.left;
            }
            //на место узла встает наименьший узел правого поддерева
            Node next = node.right;
            while (next.left != null) {
                next = next.left;
            }
            next.right = deleteMin(node.right);
            next.left = node.left;
            return balance(next);
        }
        return balance(node);
    }

    private Node deleteMin(Node node) {
        if (node.left == null) {
            return node.right;
        }
        node.left = deleteMin(node.left);
        return balance(node);
    }

    private int height(Node node) {
        return node == null ? 0 : node.height;
    }

    private int difference(Node node) {
        return height(node.left) - height(node.right);
    }

    private void updateHeight(Node node) {
        node.height = Math.max(height(node.left), height(node.right)) + 1;
    }

    //если высоты поддеревьев разошлись на 2, хватает одного или двух поворотов
    private Node balance(Node node) {
        updateHeight(node);
        if (difference(node) > 1) {
            if (difference(node.left) < 0) {
                node.left = rotateLeft(node.left);
            }
            return rotateRight(node);
        }
        if (difference(node) < -1) {
            if (difference(node.right) > 0) {
                node.right = rotateRight(node.right);
            }
            return rotateLeft(node);
        }
        return node;
    }

    private Node rotateLeft(Node node) {
        Node top = node.right;
        node.right = top.left;
        top.left = node;
        updateHeight(node);
        updateHeight(top);
        return top;
    }

    private Node rotateRight(Node node) {
        Node top = node.left;
        node.left = top.right;
        top.right = node;
        updateHeight(node);
        updateHeight(top);
        return top;
    }

    /////////////////////////////////////////////////////////////////////////
    //////  Методы интерфейса, которые заданием не требуются
    /////////////////////////////////////////////////////////////////////////

    @Override
    public boolean containsValue(Object value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Map<? extends Integer, ? extends String> m) {
        throw new UnsupportedOperationException();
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
    public Set<Entry<Integer, String>> entrySet() {
        throw new UnsupportedOperationException();
    }
}
