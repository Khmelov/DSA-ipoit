package by.it.group510971.m_dunay.lesson11;

import java.util.Collection;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Set;

public class MyLinkedHashSet<E> implements Set<E> {
    private Node<E>[] buckets;
    private Node<E> head;
    private Node<E> tail;
    private int size;
    private static final int DEFAULT_CAPACITY = 16;

    private static class Node<E> {
        E data;
        Node<E> next;        // цепочка в бакете
        Node<E> prevOrder;   // предыдущий по порядку добавления
        Node<E> nextOrder;   // следующий по порядку добавления

        Node(E data) {
            this.data = data;
        }
    }

    @SuppressWarnings("unchecked")
    public MyLinkedHashSet() {
        buckets = new Node[DEFAULT_CAPACITY];
        size = 0;
    }

    private int getIndex(Object o) {
        if (o == null) return 0;
        return (o.hashCode() & 0x7fffffff) % buckets.length;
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
        for (int i = 0; i < buckets.length; i++) {
            buckets[i] = null;
        }
        head = null;
        tail = null;
        size = 0;
    }

    @Override
    public boolean add(E e) {
        int index = getIndex(e);
        Node<E> cur = buckets[index];
        while (cur != null) {
            if (cur.data == null ? e == null : cur.data.equals(e)) {
                return false;
            }
            cur = cur.next;
        }
        Node<E> node = new Node<>(e);
        node.next = buckets[index];
        buckets[index] = node;

        if (tail == null) {
            head = tail = node;
        } else {
            tail.nextOrder = node;
            node.prevOrder = tail;
            tail = node;
        }
        size++;
        return true;
    }

    @Override
    public boolean contains(Object o) {
        int index = getIndex(o);
        Node<E> cur = buckets[index];
        while (cur != null) {
            if (cur.data == null ? o == null : cur.data.equals(o)) {
                return true;
            }
            cur = cur.next;
        }
        return false;
    }

    @Override
    public boolean remove(Object o) {
        int index = getIndex(o);
        Node<E> cur = buckets[index];
        Node<E> prev = null;
        while (cur != null) {
            if (cur.data == null ? o == null : cur.data.equals(o)) {
                // вырезаем из бакета
                if (prev == null) buckets[index] = cur.next;
                else prev.next = cur.next;

                // вырезаем из order-списка
                if (cur.prevOrder != null) cur.prevOrder.nextOrder = cur.nextOrder;
                else head = cur.nextOrder;

                if (cur.nextOrder != null) cur.nextOrder.prevOrder = cur.prevOrder;
                else tail = cur.prevOrder;

                size--;
                return true;
            }
            prev = cur;
            cur = cur.next;
        }
        return false;
    }

    @Override
    public String toString() {
        if (size == 0) return "[]";
        String result = "[";
        Node<E> cur = head;
        while (cur != null) {
            result += cur.data;
            if (cur.nextOrder != null) result += ", ";
            cur = cur.nextOrder;
        }
        return result + "]";
    }

    @Override
    public Iterator<E> iterator() {
        return new Iterator<E>() {
            private Node<E> cur = head;

            @Override
            public boolean hasNext() {
                return cur != null;
            }

            @Override
            public E next() {
                if (cur == null) throw new NoSuchElementException();
                E data = cur.data;
                cur = cur.nextOrder;
                return data;
            }
        };
    }

    @Override
    public boolean containsAll(Collection<?> c) {
        for (Object o : c) {
            if (!contains(o)) return false;
        }
        return true;
    }

    @Override
    public boolean addAll(Collection<? extends E> c) {
        boolean changed = false;
        for (E e : c) {
            if (add(e)) changed = true;
        }
        return changed;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        boolean changed = false;
        for (Object o : c) {
            if (remove(o)) changed = true;
        }
        return changed;
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        boolean changed = false;
        Node<E> cur = head;
        while (cur != null) {
            Node<E> next = cur.nextOrder;
            if (!c.contains(cur.data)) {
                remove(cur.data);
                changed = true;
            }
            cur = next;
        }
        return changed;
    }

    @Override
    public Object[] toArray() {
        Object[] result = new Object[size];
        int i = 0;
        Node<E> cur = head;
        while (cur != null) {
            result[i++] = cur.data;
            cur = cur.nextOrder;
        }
        return result;
    }

    @SuppressWarnings("unchecked")
    @Override
    public <T> T[] toArray(T[] a) {
        if (a.length < size) return (T[]) toArray();
        int i = 0;
        Node<E> cur = head;
        while (cur != null) {
            a[i++] = (T) cur.data;
            cur = cur.nextOrder;
        }
        if (a.length > size) a[size] = null;
        return a;
    }

    @Override
    public boolean equals(Object o) {
        if (o == this) return true;
        if (!(o instanceof Set)) return false;
        Set<?> other = (Set<?>) o;
        if (other.size() != size) return false;
        for (Object e : other) {
            if (!contains(e)) return false;
        }
        return true;
    }

    @Override
    public int hashCode() {
        int h = 0;
        Node<E> cur = head;
        while (cur != null) {
            if (cur.data != null) h += cur.data.hashCode();
            cur = cur.nextOrder;
        }
        return h;
    }
}