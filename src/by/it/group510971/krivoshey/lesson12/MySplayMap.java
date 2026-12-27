package by.it.group510971.krivoshey.lesson12;

import java.util.Collection;
import java.util.Comparator;
import java.util.Map;
import java.util.NavigableMap;
import java.util.NavigableSet;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.SortedMap;

//словарь на splay-дереве: каждый запрошенный ключ поднимается в корень,
//поэтому часто используемые ключи находятся быстро, а в среднем операция стоит O(log n)
public class MySplayMap implements NavigableMap<Integer, String> {

    private static class Node {
        final Integer key;
        String value;
        Node left;
        Node right;

        Node(Integer key, String value) {
            this.key = key;
            this.value = value;
        }
    }

    private Node root;
    private int size = 0;

    /////////////////////////////////////////////////////////////////////////
    //////  Обязательные к реализации методы
    /////////////////////////////////////////////////////////////////////////

    @Override
    public String toString() {
        StringBuilder out = new StringBuilder("{");
        String delimiter = "";
        for (Node node : sortedNodes()) {
            out.append(delimiter).append(node.key).append("=").append(node.value);
            delimiter = ", ";
        }
        return out.append("}").toString();
    }

    @Override
    public String put(Integer key, String value) {
        if (containsKey(key)) {         //после проверки ключ или его сосед уже в корне
            String previous = root.value;
            root.value = value;
            return previous;
        }
        Node node = new Node(key, value);
        if (root != null) {
            //делим дерево по корню на две части вокруг нового узла
            if (key.compareTo(root.key) < 0) {
                node.left = root.left;
                node.right = root;
                root.left = null;
            } else {
                node.right = root.right;
                node.left = root;
                root.right = null;
            }
        }
        root = node;
        size++;
        return null;
    }

    @Override
    public String remove(Object key) {
        if (!containsKey(key)) {
            return null;
        }
        String previous = root.value;
        Node right = root.right;
        root = root.left;
        if (root == null) {
            root = right;
        } else {
            //все ключи слева меньше удаленного, поэтому в корень поднимется наибольший из них
            //и его правое поддерево окажется пустым
            splay((Integer) key);
            root.right = right;
        }
        size--;
        return previous;
    }

    @Override
    public String get(Object key) {
        return containsKey(key) ? root.value : null;
    }

    @Override
    public boolean containsKey(Object key) {
        splay((Integer) key);
        return root != null && root.key.equals(key);
    }

    @Override
    public boolean containsValue(Object value) {
        for (Node node : sortedNodes()) {
            if (value == null ? node.value == null : value.equals(node.value)) {
                return true;
            }
        }
        return false;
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

    //headMap и tailMap возвращают новый словарь с копией нужных пар: ключи < toKey
    @Override
    public SortedMap<Integer, String> headMap(Integer toKey) {
        MySplayMap result = new MySplayMap();
        for (Node node : sortedNodes()) {
            if (node.key.compareTo(toKey) < 0) {
                result.put(node.key, node.value);
            }
        }
        return result;
    }

    //ключи >= fromKey
    @Override
    public SortedMap<Integer, String> tailMap(Integer fromKey) {
        MySplayMap result = new MySplayMap();
        for (Node node : sortedNodes()) {
            if (node.key.compareTo(fromKey) >= 0) {
                result.put(node.key, node.value);
            }
        }
        return result;
    }

    @Override
    public Integer firstKey() {
        checkNotEmpty();
        return minimum(root);
    }

    @Override
    public Integer lastKey() {
        checkNotEmpty();
        return maximum(root);
    }

    //наибольший ключ < key
    @Override
    public Integer lowerKey(Integer key) {
        splay(key);
        if (root == null) {
            return null;
        }
        return root.key.compareTo(key) < 0 ? root.key : maximum(root.left);
    }

    //наибольший ключ <= key
    @Override
    public Integer floorKey(Integer key) {
        return containsKey(key) ? root.key : lowerKey(key);
    }

    //наименьший ключ >= key
    @Override
    public Integer ceilingKey(Integer key) {
        return containsKey(key) ? root.key : higherKey(key);
    }

    //наименьший ключ > key
    @Override
    public Integer higherKey(Integer key) {
        splay(key);
        if (root == null) {
            return null;
        }
        return root.key.compareTo(key) > 0 ? root.key : minimum(root.right);
    }

    //крайние ключи поддерева. Найденный ключ поднимается в корень,
    //иначе повторный поиск по длинной ветке снова занял бы O(n)
    private Integer minimum(Node node) {
        if (node == null) {
            return null;
        }
        while (node.left != null) {
            node = node.left;
        }
        splay(node.key);
        return node.key;
    }

    private Integer maximum(Node node) {
        if (node == null) {
            return null;
        }
        while (node.right != null) {
            node = node.right;
        }
        splay(node.key);
        return node.key;
    }

    //поднимает в корень узел с этим ключом, а если его нет - последний узел на пути поиска.
    //идем сверху вниз и отцепляем ветки: меньшие ключи собираем в less, большие - в greater
    private void splay(Integer key) {
        if (root == null) {
            return;
        }
        //header.right - начало дерева less, header.left - начало дерева greater
        Node header = new Node(null, null);
        Node less = header;
        Node greater = header;
        Node top = root;
        while (true) {
            int compare = key.compareTo(top.key);
            if (compare < 0 && top.left != null) {
                if (key.compareTo(top.left.key) < 0) {
                    Node child = top.left;      //два шага в одну сторону: поворот вправо
                    top.left = child.right;
                    child.right = top;
                    top = child;
                    if (top.left == null) {
                        break;
                    }
                }
                greater.left = top;
                greater = top;
                top = top.left;
            } else if (compare > 0 && top.right != null) {
                if (key.compareTo(top.right.key) > 0) {
                    Node child = top.right;     //два шага в одну сторону: поворот влево
                    top.right = child.left;
                    child.left = top;
                    top = child;
                    if (top.right == null) {
                        break;
                    }
                }
                less.right = top;
                less = top;
                top = top.right;
            } else {
                break;
            }
        }
        less.right = top.left;
        greater.left = top.right;
        top.left = header.right;
        top.right = header.left;
        root = top;
    }

    //все узлы по возрастанию ключей. Дерево может вытянуться в цепочку,
    //поэтому вместо рекурсии используется стек на массиве
    private Node[] sortedNodes() {
        Node[] sorted = new Node[size];
        Node[] stack = new Node[size];
        int depth = 0;
        int count = 0;
        Node node = root;
        while (node != null || depth > 0) {
            while (node != null) {
                stack[depth++] = node;
                node = node.left;
            }
            node = stack[--depth];
            sorted[count++] = node;
            node = node.right;
        }
        return sorted;
    }

    private void checkNotEmpty() {
        if (size == 0) {
            throw new NoSuchElementException();
        }
    }

    //null означает естественный порядок ключей
    @Override
    public Comparator<? super Integer> comparator() {
        return null;
    }

    /////////////////////////////////////////////////////////////////////////
    //////  Методы интерфейса, которые заданием не требуются
    /////////////////////////////////////////////////////////////////////////

    @Override
    public Entry<Integer, String> lowerEntry(Integer key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Entry<Integer, String> floorEntry(Integer key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Entry<Integer, String> ceilingEntry(Integer key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Entry<Integer, String> higherEntry(Integer key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Entry<Integer, String> firstEntry() {
        throw new UnsupportedOperationException();
    }

    @Override
    public Entry<Integer, String> lastEntry() {
        throw new UnsupportedOperationException();
    }

    @Override
    public Entry<Integer, String> pollFirstEntry() {
        throw new UnsupportedOperationException();
    }

    @Override
    public Entry<Integer, String> pollLastEntry() {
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

    @Override
    public SortedMap<Integer, String> subMap(Integer fromKey, Integer toKey) {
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
