package by.it.group510971.stryhelski.lesson09;

import java.util.*;

public class ListC<E> implements ArrayListOps<E> {
    public String toString() {
        return display();
    }

    private Object[] items = new Object[8];
    private int size;

    public int size() {
        return size;
    }

    @SuppressWarnings("unchecked")
    public E get(int i) {
        return (E) items[Objects.checkIndex(i, size)];
    }

    public E set(int i, E x) {
        E old = get(i);
        items[i] = x;
        return old;
    }

    public void add(int i, E x) {
        Objects.checkIndex(i, size + 1);
        if (size == items.length) items = Arrays.copyOf(items, size * 2);
        System.arraycopy(items, i, items, i + 1, size - i);
        items[i] = x;
        size++;
    }

    public E remove(int i) {
        E old = get(i);
        System.arraycopy(items, i + 1, items, i, size - i - 1);
        items[--size] = null;
        return old;
    }

    public void clear() {
        while (size > 0) items[--size] = null;
    }
}
