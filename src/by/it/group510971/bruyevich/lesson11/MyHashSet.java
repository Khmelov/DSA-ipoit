package by.it.group510971.bruyevich.lesson11;

import java.util.*;

public class MyHashSet<E> implements Set<E> {
    private static class Node<T> {
        T value;
        Node<T> next;

        Node(T v, Node<T> n) {
            value = v;
            next = n;
        }
    }

    private Node<E>[] table;
    private int size;

    @SuppressWarnings("unchecked")
    public MyHashSet() {
        table = (Node<E>[]) new Node[16];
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
        for (Node<E> n = table[bucket(o)]; n != null; n = n.next) if (Objects.equals(n.value, o)) return true;
        return false;
    }

    @Override
    public boolean add(E e) {
        int b = bucket(e);
        for (Node<E> n = table[b]; n != null; n = n.next) if (Objects.equals(n.value, e)) return false;
        table[b] = new Node<>(e, table[b]);
        size++;
        if (size > table.length * 3 / 4) resize();
        return true;
    }

    @SuppressWarnings("unchecked")
    private void resize() {
        Node<E>[] old = table;
        table = (Node<E>[]) new Node[old.length * 2];
        for (Node<E> h : old)
            for (Node<E> n = h; n != null; ) {
                Node<E> next = n.next;
                int b = bucket(n.value);
                n.next = table[b];
                table[b] = n;
                n = next;
            }
    }

    @Override
    public boolean remove(Object o) {
        int b = bucket(o);
        Node<E> p = null, n = table[b];
        while (n != null) {
            if (Objects.equals(n.value, o)) {
                if (p == null) table[b] = n.next;
                else p.next = n.next;
                size--;
                return true;
            }
            p = n;
            n = n.next;
        }
        return false;
    }

    @Override
    public void clear() {
        Arrays.fill(table, null);
        size = 0;
    }

    @Override
    public Iterator<E> iterator() {
        Object[] values = toArray();
        return new Iterator<>() {
            int i, last = -1;

            public boolean hasNext() {
                return i < values.length;
            }

            @SuppressWarnings("unchecked")
            public E next() {
                if (!hasNext()) throw new NoSuchElementException();
                last = i;
                return (E) values[i++];
            }

            public void remove() {
                if (last < 0) throw new IllegalStateException();
                MyHashSet.this.remove(values[last]);
                last = -1;
            }
        };
    }

    @Override
    public Object[] toArray() {
        Object[] a = new Object[size];
        int i = 0;
        for (Node<E> h : table) for (Node<E> n = h; n != null; n = n.next) a[i++] = n.value;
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
        for (Object x : c) ch |= remove(x);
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
