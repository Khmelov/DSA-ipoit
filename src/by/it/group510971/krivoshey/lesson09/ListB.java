package by.it.group510971.krivoshey.lesson09;

import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;
import java.util.NoSuchElementException;

//список на основе односвязных узлов
public class ListB<E> implements List<E> {

    private static class Node<E> {
        E value;
        Node<E> next;

        Node(E value, Node<E> next) {
            this.value = value;
            this.next = next;
        }
    }

    //фиктивный узел перед первым элементом: с ним вставка и удаление
    //в начале списка ничем не отличаются от вставки и удаления в середине
    private final Node<E> head = new Node<>(null, null);
    private Node<E> tail = head;    //последний узел, нужен для добавления в конец за O(1)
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
    public boolean add(E e) {
        insertAfter(tail, e);
        return true;
    }

    @Override
    public E remove(int index) {
        checkIndex(index, size - 1);
        return removeAfter(nodeBefore(index));
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public void add(int index, E element) {
        checkIndex(index, size);
        insertAfter(index == size ? tail : nodeBefore(index), element);
    }

    @Override
    public boolean remove(Object o) {
        for (Node<E> node = head; node.next != null; node = node.next) {
            if (same(node.next.value, o)) {
                removeAfter(node);
                return true;
            }
        }
        return false;
    }

    @Override
    public E set(int index, E element) {
        checkIndex(index, size - 1);
        Node<E> node = nodeBefore(index).next;
        E previous = node.value;
        node.value = element;
        return previous;
    }

    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    @Override
    public void clear() {
        head.next = null;
        tail = head;
        size = 0;
    }

    @Override
    public int indexOf(Object o) {
        int index = 0;
        for (Node<E> node = head.next; node != null; node = node.next) {
            if (same(node.value, o)) {
                return index;
            }
            index++;
        }
        return -1;
    }

    @Override
    public E get(int index) {
        checkIndex(index, size - 1);
        return nodeBefore(index).next.value;
    }

    @Override
    public boolean contains(Object o) {
        return indexOf(o) >= 0;
    }

    @Override
    public int lastIndexOf(Object o) {
        int index = 0;
        int last = -1;
        for (Node<E> node = head.next; node != null; node = node.next) {
            if (same(node.value, o)) {
                last = index;
            }
            index++;
        }
        return last;
    }

    private void insertAfter(Node<E> node, E element) {
        node.next = new Node<>(element, node.next);
        if (node == tail) {
            tail = node.next;
        }
        size++;
    }

    private E removeAfter(Node<E> node) {
        Node<E> removed = node.next;
        node.next = removed.next;
        if (removed == tail) {
            tail = node;
        }
        size--;
        return removed.value;
    }

    //узел, после которого стоит элемент с этим индексом
    private Node<E> nodeBefore(int index) {
        Node<E> node = head;
        for (int i = 0; i < index; i++) {
            node = node.next;
        }
        return node;
    }

    private void checkIndex(int index, int max) {
        if (index < 0 || index > max) {
            throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + size);
        }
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
            private Node<E> node = head.next;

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
    public boolean addAll(int index, Collection<? extends E> c) {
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
    public List<E> subList(int fromIndex, int toIndex) {
        throw new UnsupportedOperationException();
    }

    @Override
    public ListIterator<E> listIterator(int index) {
        throw new UnsupportedOperationException();
    }

    @Override
    public ListIterator<E> listIterator() {
        throw new UnsupportedOperationException();
    }

    @Override
    public <T> T[] toArray(T[] a) {
        throw new UnsupportedOperationException();
    }
}
