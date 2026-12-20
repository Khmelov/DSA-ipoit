package by.it.group510971.m_dunay.lesson11;

import java.util.Collection;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Set;

public class MyHashSet<E> implements Set<E> {
    private Node<E>[] buckets;
    private int size;
    private static final int DEFAULT_CAPACITY = 16;

    private static class Node<E> {
        E data;
        Node<E> next;

        Node(E data) {
            this.data = data;
        }
    }

    @SuppressWarnings("unchecked")
    public MyHashSet() {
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
        size++;
        return true;
    }

    @Override
    public boolean remove(Object o) {
        int index = getIndex(o);
        Node<E> cur = buckets[index];
        Node<E> prev = null;
        while (cur != null) {
            if (cur.data == null ? o == null : cur.data.equals(o)) {
                if (prev == null) {
                    buckets[index] = cur.next;
                } else {
                    prev.next = cur.next;
                }
                size--;
                return true;
            }
            prev = cur;
            cur = cur.next;
        }
        return false;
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
    public String toString() {
        if (size == 0) return "[]";
        String result = "[";
        boolean first = true;
        for (int i = 0; i < buckets.length; i++) {
            Node<E> cur = buckets[i];
            while (cur != null) {
                if (!first) result += ", ";
                result += cur.data;
                first = false;
                cur = cur.next;
            }
        }
        return result + "]";
    }

    @Override
    public Iterator<E> iterator() {
        return new Iterator<E>() {
            private int bucketIndex = 0;
            private Node<E> current = null;

            private void advance() {
                while (current == null && bucketIndex < buckets.length) {
                    current = buckets[bucketIndex++];
                }
            }

            @Override
            public boolean hasNext() {
                advance();
                return current != null;
            }

            @Override
            public E next() {
                if (!hasNext()) throw new NoSuchElementException();
                E data = current.data;
                current = current.next;
                return data;
            }
        };
    }

    @Override
    public Object[] toArray() {
        Object[] result = new Object[size];
        int i = 0;
        for (int b = 0; b < buckets.length; b++) {
            Node<E> cur = buckets[b];
            while (cur != null) {
                result[i++] = cur.data;
                cur = cur.next;
            }
        }
        return result;
    }

    @SuppressWarnings("unchecked")
    @Override
    public <T> T[] toArray(T[] a) {
        if (a.length < size) return (T[]) toArray();
        int i = 0;
        for (int b = 0; b < buckets.length; b++) {
            Node<E> cur = buckets[b];
            while (cur != null) {
                a[i++] = (T) cur.data;
                cur = cur.next;
            }
        }
        if (a.length > size) a[size] = null;
        return a;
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
        for (int b = 0; b < buckets.length; b++) {
            Node<E> cur = buckets[b];
            Node<E> prev = null;
            while (cur != null) {
                Node<E> next = cur.next;
                if (!c.contains(cur.data)) {
                    if (prev == null) buckets[b] = next;
                    else prev.next = next;
                    size--;
                    changed = true;
                } else {
                    prev = cur;
                }
                cur = next;
            }
        }
        return changed;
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
        for (int b = 0; b < buckets.length; b++) {
            Node<E> cur = buckets[b];
            while (cur != null) {
                if (cur.data != null) h += cur.data.hashCode();
                cur = cur.next;
            }
        }
        return h;
    }
}
