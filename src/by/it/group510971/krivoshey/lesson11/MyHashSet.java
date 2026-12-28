package by.it.group510971.krivoshey.lesson11;

import java.util.Collection;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Set;

//множество на хеш-таблице, коллизии хранятся в односвязных списках
@SuppressWarnings("unchecked")
public class MyHashSet<E> implements Set<E> {

    private static class Node<E> {
        final E value;
        Node<E> next;   //следующий элемент той же корзины

        Node(E value, Node<E> next) {
            this.value = value;
            this.next = next;
        }
    }

    private Node<E>[] table = (Node<E>[]) new Node[16];
    private int size = 0;

    /////////////////////////////////////////////////////////////////////////
    //////  Обязательные к реализации методы
    /////////////////////////////////////////////////////////////////////////

    @Override
    public int size() {
        return size;
    }

    @Override
    public void clear() {
        for (int i = 0; i < table.length; i++) {
            table[i] = null;
        }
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
        int i = bucket(element, table.length);
        table[i] = new Node<>(element, table[i]);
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

    //номер корзины. Размер таблицы - степень двойки, поэтому остаток от деления
    //заменен на &, а старшие биты хеша подмешаны к младшим
    private int bucket(Object element, int length) {
        int hash = element == null ? 0 : element.hashCode();
        return (hash ^ (hash >>> 16)) & (length - 1);
    }

    //таблица удваивается при заполнении на 3/4, поэтому списки остаются короткими
    private void resize() {
        Node<E>[] bigger = (Node<E>[]) new Node[table.length * 2];
        for (Node<E> head : table) {
            Node<E> node = head;
            while (node != null) {
                Node<E> next = node.next;
                int i = bucket(node.value, bigger.length);
                node.next = bigger[i];
                bigger[i] = node;
                node = next;
            }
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
    public Iterator<E> iterator() {
        return new Iterator<>() {
            private int i = 0;
            private Node<E> node = null;

            @Override
            public boolean hasNext() {
                while (node == null && i < table.length) {
                    node = table[i++];
                }
                return node != null;
            }

            @Override
            public E next() {
                if (!hasNext()) {
                    throw new NoSuchElementException();
                }
                E value = node.value;
                node = node.next;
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
    public boolean containsAll(Collection<?> c) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean addAll(Collection<? extends E> c) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        throw new UnsupportedOperationException();
    }

    @Override
    public <T> T[] toArray(T[] a) {
        throw new UnsupportedOperationException();
    }
}
