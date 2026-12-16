package by.it.group510971.petuk.lesson11;

import java.util.Collection;
import java.util.Iterator;
import java.util.Set;

public class MyTreeSet<E> implements Set<E> {

    private E[] elements;
    private int size;

    @SuppressWarnings("unchecked")
    public MyTreeSet() {
        elements = (E[]) new Object[10];
        size = 0;
    }

    @SuppressWarnings("unchecked")
    private int compare(E a, E b) {
        return ((Comparable<? super E>) a).compareTo(b);
    }

    @SuppressWarnings("unchecked")
    private void ensureCapacity(int minCapacity) {
        if (minCapacity > elements.length) {
            int newCap = elements.length + (elements.length >> 1);
            if (newCap < minCapacity) newCap = minCapacity;
            E[] newArr = (E[]) new Object[newCap];
            for (int i = 0; i < size; i++) newArr[i] = elements[i];
            elements = newArr;
        }
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < size; i++) {
            sb.append(elements[i]);
            if (i < size - 1) sb.append(", ");
        }
        sb.append("]");
        return sb.toString();
    }

    @Override
    public int size() { return size; }

    @Override
    public boolean isEmpty() { return size == 0; }

    @Override
    public void clear() {
        for (int i = 0; i < size; i++) elements[i] = null;
        size = 0;
    }

    private int binarySearch(Object o) {
        int lo = 0, hi = size - 1;
        @SuppressWarnings("unchecked")
        E key = (E) o;
        while (lo <= hi) {
            int mid = (lo + hi) >>> 1;
            int cmp = compare(key, elements[mid]);
            if (cmp == 0) return mid;
            if (cmp < 0) hi = mid - 1;
            else lo = mid + 1;
        }
        return -(lo + 1);
    }

    @Override
    public boolean add(E e) {
        int idx = binarySearch(e);
        if (idx >= 0) return false;
        int pos = -idx - 1;
        ensureCapacity(size + 1);
        for (int i = size; i > pos; i--) elements[i] = elements[i - 1];
        elements[pos] = e;
        size++;
        return true;
    }

    @Override
    public boolean remove(Object o) {
        int idx = binarySearch(o);
        if (idx < 0) return false;
        for (int i = idx; i < size - 1; i++) elements[i] = elements[i + 1];
        elements[--size] = null;
        return true;
    }

    @Override
    public boolean contains(Object o) {
        return binarySearch(o) >= 0;
    }

    @Override
    public boolean containsAll(Collection<?> c) {
        for (Object o : c) if (!contains(o)) return false;
        return true;
    }

    @Override
    public boolean addAll(Collection<? extends E> c) {
        boolean changed = false;
        for (E e : c) if (add(e)) changed = true;
        return changed;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        boolean changed = false;
        int i = 0;
        while (i < size) {
            if (c.contains(elements[i])) {
                remove(elements[i]);
                changed = true;
            } else {
                i++;
            }
        }
        return changed;
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        boolean changed = false;
        int i = 0;
        while (i < size) {
            if (!c.contains(elements[i])) {
                remove(elements[i]);
                changed = true;
            } else {
                i++;
            }
        }
        return changed;
    }

    @Override public Iterator<E> iterator() { return null; }
    @Override public Object[] toArray() { return new Object[0]; }
    @Override public <T> T[] toArray(T[] a) { return null; }
}