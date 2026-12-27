package by.it.group510971.krivoshey.lesson12;

import java.util.Collection;
import java.util.Comparator;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.SortedMap;

//словарь на красно-черном дереве. Свойства дерева:
//1) корень черный; 2) у красного узла дети черные (пустое поддерево тоже считается черным);
//3) на любом пути от узла до пустого поддерева одинаковое число черных узлов
public class MyRbMap implements SortedMap<Integer, String> {

    private static class Node {
        Integer key;
        String value;
        boolean red = true;
        Node left;
        Node right;
        Node parent;

        Node(Integer key, String value, Node parent) {
            this.key = key;
            this.value = value;
            this.parent = parent;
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
        Node parent = null;
        Node node = root;
        while (node != null) {
            int compare = key.compareTo(node.key);
            if (compare == 0) {
                String previous = node.value;
                node.value = value;
                return previous;
            }
            parent = node;
            node = compare < 0 ? node.left : node.right;
        }
        Node added = new Node(key, value, parent);
        if (parent == null) {
            root = added;
        } else if (key.compareTo(parent.key) < 0) {
            parent.left = added;
        } else {
            parent.right = added;
        }
        size++;
        fixAfterInsert(added);
        return null;
    }

    @Override
    public String remove(Object key) {
        Node node = find(key);
        if (node == null) {
            return null;
        }
        String previous = node.value;
        if (node.left != null && node.right != null) {
            //переносим сюда данные следующего по порядку узла и удаляем уже его:
            //у него не больше одного ребенка
            Node next = node.right;
            while (next.left != null) {
                next = next.left;
            }
            node.key = next.key;
            node.value = next.value;
            node = next;
        }
        Node child = node.left != null ? node.left : node.right;
        Node parent = node.parent;
        replace(node, child);
        if (!node.red) {
            fixAfterDelete(child, parent);
        }
        size--;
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
    public boolean containsValue(Object value) {
        return containsValue(root, value);
    }

    private boolean containsValue(Node node, Object value) {
        return node != null
               && ((value == null ? node.value == null : value.equals(node.value))
                   || containsValue(node.left, value)
                   || containsValue(node.right, value));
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
        MyRbMap result = new MyRbMap();
        copy(root, null, toKey, result);
        return result;
    }

    //ключи >= fromKey
    @Override
    public SortedMap<Integer, String> tailMap(Integer fromKey) {
        MyRbMap result = new MyRbMap();
        copy(root, fromKey, null, result);
        return result;
    }

    //копирует пары с ключами from <= key < to, лишние поддеревья не просматриваются
    private void copy(Node node, Integer from, Integer to, MyRbMap result) {
        if (node == null) {
            return;
        }
        boolean fromOk = from == null || node.key.compareTo(from) >= 0;
        boolean toOk = to == null || node.key.compareTo(to) < 0;
        if (fromOk) {
            copy(node.left, from, to, result);
        }
        if (fromOk && toOk) {
            result.put(node.key, node.value);
        }
        if (toOk) {
            copy(node.right, from, to, result);
        }
    }

    @Override
    public Integer firstKey() {
        checkNotEmpty();
        Node node = root;
        while (node.left != null) {
            node = node.left;
        }
        return node.key;
    }

    @Override
    public Integer lastKey() {
        checkNotEmpty();
        Node node = root;
        while (node.right != null) {
            node = node.right;
        }
        return node.key;
    }

    private Node find(Object key) {
        Integer wanted = (Integer) key;
        Node node = root;
        while (node != null && !wanted.equals(node.key)) {
            node = wanted.compareTo(node.key) < 0 ? node.left : node.right;
        }
        return node;
    }

    //новый узел красный, поэтому нарушиться могло только свойство 2
    private void fixAfterInsert(Node node) {
        while (isRed(node.parent)) {
            Node parent = node.parent;
            Node grand = parent.parent;     //есть всегда: красный узел не бывает корнем
            boolean parentIsLeft = parent == grand.left;
            Node uncle = parentIsLeft ? grand.right : grand.left;
            if (isRed(uncle)) {
                //красный дядя: перекрашиваем и поднимаем проблему на два уровня
                parent.red = false;
                uncle.red = false;
                grand.red = true;
                node = grand;
            } else {
                //черный дядя: хватает одного или двух поворотов
                if (node == (parentIsLeft ? parent.right : parent.left)) {
                    rotate(parent, parentIsLeft);
                    parent = node;
                }
                parent.red = false;
                grand.red = true;
                rotate(grand, !parentIsLeft);
                break;
            }
        }
        root.red = false;
    }

    //путям через node не хватает одного черного узла (node может быть пустым)
    private void fixAfterDelete(Node node, Node parent) {
        while (node != root && !isRed(node)) {
            boolean isLeft = node == parent.left;
            Node brother = isLeft ? parent.right : parent.left;
            if (brother.red) {
                //красный брат: поворотом сводим к случаю черного брата
                brother.red = false;
                parent.red = true;
                rotate(parent, isLeft);
                brother = isLeft ? parent.right : parent.left;
            }
            Node near = isLeft ? brother.left : brother.right;
            Node far = isLeft ? brother.right : brother.left;
            if (!isRed(near) && !isRed(far)) {
                //оба племянника черные: перекрашиваем брата и поднимаемся выше
                brother.red = true;
                node = parent;
                parent = node.parent;
            } else {
                if (!isRed(far)) {
                    near.red = false;
                    brother.red = true;
                    rotate(brother, !isLeft);
                    far = brother;
                    brother = near;
                }
                brother.red = parent.red;
                parent.red = false;
                far.red = false;
                rotate(parent, isLeft);
                node = root;
            }
        }
        if (node != null) {
            node.red = false;
        }
    }

    private boolean isRed(Node node) {
        return node != null && node.red;
    }

    //поворот влево или вправо вокруг node
    private void rotate(Node node, boolean toLeft) {
        Node top = toLeft ? node.right : node.left;
        Node middle = toLeft ? top.left : top.right;
        replace(node, top);
        if (toLeft) {
            node.right = middle;
            top.left = node;
        } else {
            node.left = middle;
            top.right = node;
        }
        node.parent = top;
        if (middle != null) {
            middle.parent = node;
        }
    }

    //ставит other на место node у его родителя
    private void replace(Node node, Node other) {
        if (node.parent == null) {
            root = other;
        } else if (node == node.parent.left) {
            node.parent.left = other;
        } else {
            node.parent.right = other;
        }
        if (other != null) {
            other.parent = node.parent;
        }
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
