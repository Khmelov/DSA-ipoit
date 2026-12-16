package by.it.group510971.stryhelski.lesson11;

import java.util.*;

public class MyTreeSet<E> implements SetOps<E> {
    public String toString() {
        return display();
    }

    private Object[] items = new Object[8];
    private int size;

    public int size() {
        return size;
    }

    @SuppressWarnings("unchecked")
    private int search(Object x) {
        Comparable<Object> key = (Comparable<Object>) Objects.requireNonNull(x);
        int lo = 0, hi = size;
        while (lo < hi) {
            int mid = (lo + hi) >>> 1;
            int cmp = key.compareTo(items[mid]);
            if (cmp == 0) return mid;
            if (cmp < 0) hi = mid;
            else lo = mid + 1;
        }
        return -lo - 1;
    }

    public boolean contains(Object x) {
        return search(x) >= 0;
    }

    public boolean add(E x) {
        int i = search(x);
        if (i >= 0) return false;
        i = -i - 1;
        if (size == items.length) items = Arrays.copyOf(items, size * 2);
        System.arraycopy(items, i, items, i + 1, size - i);
        items[i] = x;
        size++;
        return true;
    }

    public boolean remove(Object x) {
        int i = search(x);
        if (i < 0) return false;
        System.arraycopy(items, i + 1, items, i, size - i - 1);
        items[--size] = null;
        return true;
    }

    public void clear() {
        while (size > 0) items[--size] = null;
    }

    public Iterator<E> iterator() {
        return new Iterator<>() {
            int cursor;

            public boolean hasNext() {
                return cursor < size;
            }

            @SuppressWarnings("unchecked")
            public E next() {
                if (!hasNext()) throw new NoSuchElementException();
                return (E) items[cursor++];
            }

            public void remove() {
                MyTreeSet.this.remove(items[--cursor]);
            }
        };
    }

    public boolean removeIf(java.util.function.Predicate<? super E> test) {
        int old = size;
        Iterator<E> it = iterator();
        while (it.hasNext()) if (test.test(it.next())) it.remove();
        return size != old;
    }
}
