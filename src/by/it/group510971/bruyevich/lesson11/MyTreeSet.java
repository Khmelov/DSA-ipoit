package by.it.group510971.bruyevich.lesson11;

import java.util.*;

public class MyTreeSet<E> implements Set<E> {
    private Object[] data = new Object[8];
    private int size;

    @SuppressWarnings("unchecked")
    private int cmp(Object a, Object b) {
        return ((Comparable<Object>) a).compareTo(b);
    }

    private int search(Object x) {
        int l = 0, r = size - 1;
        while (l <= r) {
            int m = (l + r) >>> 1, c = cmp(data[m], x);
            if (c == 0) return m;
            if (c < 0) l = m + 1;
            else r = m - 1;
        }
        return -l - 1;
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
        return search(o) >= 0;
    }

    @Override
    public boolean add(E e) {
        if (e == null) throw new NullPointerException();
        int p = search(e);
        if (p >= 0) return false;
        p = -p - 1;
        if (size == data.length) data = Arrays.copyOf(data, data.length * 2);
        System.arraycopy(data, p, data, p + 1, size - p);
        data[p] = e;
        size++;
        return true;
    }

    @Override
    public boolean remove(Object o) {
        int p;
        try {
            p = search(o);
        } catch (ClassCastException | NullPointerException ex) {
            return false;
        }
        if (p < 0) return false;
        System.arraycopy(data, p + 1, data, p, size - p - 1);
        data[--size] = null;
        return true;
    }

    @Override
    public void clear() {
        Arrays.fill(data, 0, size, null);
        size = 0;
    }

    @Override
    public Iterator<E> iterator() {
        return new Iterator<>() {
            int i, last = -1;

            public boolean hasNext() {
                return i < size;
            }

            @SuppressWarnings("unchecked")
            public E next() {
                if (!hasNext()) throw new NoSuchElementException();
                last = i;
                return (E) data[i++];
            }

            public void remove() {
                if (last < 0) throw new IllegalStateException();
                MyTreeSet.this.remove(data[last]);
                i = last;
                last = -1;
            }
        };
    }

    @Override
    public Object[] toArray() {
        return Arrays.copyOf(data, size);
    }

    @SuppressWarnings("unchecked")
    @Override
    public <T> T[] toArray(T[] a) {
        if (a.length < size) a = (T[]) java.lang.reflect.Array.newInstance(a.getClass().getComponentType(), size);
        System.arraycopy(data, 0, a, 0, size);
        if (a.length > size) a[size] = null;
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
