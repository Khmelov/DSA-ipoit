package by.it.group510971.bruyevich.lesson11;

import java.util.*;

public class MyLinkedHashSet<E> implements Set<E> {
    private static class Node<T> {
        T value;
        Node<T> bucketNext, before, after;

        Node(T v) {
            value = v;
        }
    }

    private Node<E>[] table;
    private Node<E> first, last;
    private int size;

    @SuppressWarnings("unchecked")
    public MyLinkedHashSet() {
        table = (Node<E>[]) new Node[32];
    }

    private int bucket(Object x) {
        return (x == null ? 0 : x.hashCode() ^ (x.hashCode() >>> 16)) & (table.length - 1);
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
    public boolean contains(Object o) {
        for (Node<E> n = table[bucket(o)]; n != null; n = n.bucketNext) if (Objects.equals(n.value, o)) return true;
        return false;
    }

    @Override
    public boolean add(E e) {
        int b = bucket(e);
        for (Node<E> n = table[b]; n != null; n = n.bucketNext) if (Objects.equals(n.value, e)) return false;
        Node<E> n = new Node<>(e);
        n.bucketNext = table[b];
        table[b] = n;
        n.before = last;
        if (last == null) first = n;
        else last.after = n;
        last = n;
        size++;
        return true;
    }

    @Override
    public boolean remove(Object o) {
        int b = bucket(o);
        Node<E> p = null, n = table[b];
        while (n != null) {
            if (Objects.equals(n.value, o)) {
                if (p == null) table[b] = n.bucketNext;
                else p.bucketNext = n.bucketNext;
                if (n.before == null) first = n.after;
                else n.before.after = n.after;
                if (n.after == null) last = n.before;
                else n.after.before = n.before;
                size--;
                return true;
            }
            p = n;
            n = n.bucketNext;
        }
        return false;
    }

    @Override
    public void clear() {
        Arrays.fill(table, null);
        first = last = null;
        size = 0;
    }

    @Override
    public Iterator<E> iterator() {
        return new Iterator<>() {
            Node<E> next = first, lastReturned;

            public boolean hasNext() {
                return next != null;
            }

            public E next() {
                if (next == null) throw new NoSuchElementException();
                lastReturned = next;
                next = next.after;
                return lastReturned.value;
            }

            public void remove() {
                if (lastReturned == null) throw new IllegalStateException();
                MyLinkedHashSet.this.remove(lastReturned.value);
                lastReturned = null;
            }
        };
    }

    @Override
    public Object[] toArray() {
        Object[] a = new Object[size];
        int i = 0;
        for (Node<E> n = first; n != null; n = n.after) a[i++] = n.value;
        return a;
    }

    @SuppressWarnings("unchecked")
    @Override
    public <T> T[] toArray(T[] a) {
        Object[] v = toArray();
        if (a.length < v.length)
            a = (T[]) java.lang.reflect.Array.newInstance(a.getClass().getComponentType(), v.length);
        System.arraycopy(v, 0, a, 0, v.length);
        if (a.length > v.length) a[v.length] = null;
        return a;
    }

    @Override
    public boolean containsAll(Collection<?> c) {
        for (Object x : c) if (!contains(x)) return false;
        return true;
    }

    @Override
    public boolean addAll(Collection<? extends E> c) {
        boolean ch = false;
        for (E e : c) ch |= add(e);
        return ch;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        boolean ch = false;
        Iterator<E> it = iterator();
        while (it.hasNext()) if (c.contains(it.next())) {
            it.remove();
            ch = true;
        }
        return ch;
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        boolean ch = false;
        Iterator<E> it = iterator();
        while (it.hasNext()) if (!c.contains(it.next())) {
            it.remove();
            ch = true;
        }
        return ch;
    }

    @Override
    public String toString() {
        return Arrays.toString(toArray());
    }
}
