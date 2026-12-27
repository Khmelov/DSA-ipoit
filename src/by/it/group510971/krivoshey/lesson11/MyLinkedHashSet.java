package by.it.group510971.krivoshey.lesson11;

import java.util.Collection;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Set;

//хеш-таблица, которая помнит порядок добавления элементов
@SuppressWarnings("unchecked")
public class MyLinkedHashSet<E> implements Set<E> {

    private static class Node<E> {
        final E value;
        Node<E> next;       //следующий элемент той же корзины
        Node<E> before;     //соседи по порядку добавления
        Node<E> after;

        Node(E value) {
            this.value = value;
        }
    }

    private Node<E>[] table = (Node<E>[]) new Node[16];
    private Node<E> first;  //самый старый элемент
    private Node<E> last;   //самый новый элемент
    private int size = 0;

    /////////////////////////////////////////////////////////////////////////
    //////  Обязательные к реализации методы
    /////////////////////////////////////////////////////////////////////////

    @Override
    public String toString() {
        StringBuilder out = new StringBuilder("[");
        String delimiter = "";
        for (E element : this) {
            out.append(delimiter).append(element);
            delimiter = ", ";
        }
        return out.append("]").toString();
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public void clear() {
        for (int i = 0; i < table.length; i++) {
            table[i] = null;
        }
        first = null;
        last = null;
        size = 0;
    }

    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    @Override
    public boolean add(E element) {
        if (contains(element)) {
            return false;
        }
        if (size >= table.length * 3 / 4) {
            resize();
        }
        Node<E> node = new Node<>(element);
        putInBucket(table, node);
        node.before = last;
        if (last == null) {
            first = node;
        } else {
            last.after = node;
        }
        last = node;
        size++;
        return true;
    }

    @Override
    public boolean remove(Object element) {
        int i = bucket(element, table.length);
        Node<E> previous = null;
        for (Node<E> node = table[i]; node != null; node = node.next) {
            if (same(node.value, element)) {
                if (previous == null) {
                    table[i] = node.next;
                } else {
                    previous.next = node.next;
                }
                unlink(node);
                size--;
                return true;
            }
            previous = node;
        }
        return false;
    }

    @Override
    public boolean contains(Object element) {
        int i = bucket(element, table.length);
        for (Node<E> node = table[i]; node != null; node = node.next) {
            if (same(node.value, element)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean containsAll(Collection<?> c) {
        for (Object element : c) {
            if (!contains(element)) {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean addAll(Collection<? extends E> c) {
        int before = size;
        for (E element : c) {
            add(element);
        }
        return size > before;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        return filter(c, false);
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        return filter(c, true);
    }

    //оставляет только элементы, для которых c.contains(...) == keep
    private boolean filter(Collection<?> c, boolean keep) {
        int before = size;
        for (Node<E> node = first; node != null; node = node.after) {
            if (c.contains(node.value) != keep) {
                remove(node.value);
            }
        }
        return size < before;
    }

    //исключает узел из цепочки порядка добавления
    private void unlink(Node<E> node) {
        if (node.before == null) {
            first = node.after;
        } else {
            node.before.after = node.after;
        }
        if (node.after == null) {
            last = node.before;
        } else {
            node.after.before = node.before;
        }
    }

    //номер корзины. Размер таблицы - степень двойки, поэтому остаток от деления
    //заменен на &, а старшие биты хеша подмешаны к младшим
    private int bucket(Object element, int length) {
        int hash = element == null ? 0 : element.hashCode();
        return (hash ^ (hash >>> 16)) & (length - 1);
    }

    private void putInBucket(Node<E>[] table, Node<E> node) {
        int i = bucket(node.value, table.length);
        node.next = table[i];
        table[i] = node;
    }

    //при удвоении таблицы порядок добавления не меняется, меняются только корзины
    private void resize() {
        Node<E>[] bigger = (Node<E>[]) new Node[table.length * 2];
        for (Node<E> node = first; node != null; node = node.after) {
            putInBucket(bigger, node);
        }
        table = bigger;
    }

    private static boolean same(Object a, Object b) {
        return a == null ? b == null : a.equals(b);
    }

    /////////////////////////////////////////////////////////////////////////
    //////  Дополнительные методы, полезные при отладке
    /////////////////////////////////////////////////////////////////////////

    @Override
    public Iterator<E> iterator() {
        return new Iterator<>() {
            private Node<E> node = first;

            @Override
            public boolean hasNext() {
                return node != null;
            }

            @Override
            public E next() {
                if (!hasNext()) {
                    throw new NoSuchElementException();
                }
                E value = node.value;
                node = node.after;
                return value;
            }
        };
    }

    @Override
    public Object[] toArray() {
        Object[] array = new Object[size];
        int i = 0;
        for (E element : this) {
            array[i++] = element;
        }
        return array;
    }

    /////////////////////////////////////////////////////////////////////////
    //////  Методы интерфейса, которые заданием не требуются
    /////////////////////////////////////////////////////////////////////////

    @Override
    public <T> T[] toArray(T[] a) {
        throw new UnsupportedOperationException();
    }
}
