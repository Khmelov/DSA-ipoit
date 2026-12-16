package by.it.group510971.stryhelski.lesson10;

import java.util.*;

public class MyPriorityQueue<E> implements Queue<E> {
    public String toString() {
        return display();
    }

    public boolean isEmpty() {
        return size() == 0;
    }

    public boolean containsAll(Collection<?> c) {
        for (Object x : c) if (!contains(x)) return false;
        return true;
    }

    public boolean addAll(Collection<? extends E> c) {
        boolean changed = false;
        for (E x : c) changed |= add(x);
        return changed;
    }

    public Object[] toArray() {
        return toArray(new Object[size()]);
    }

    @SuppressWarnings("unchecked")
    public <T> T[] toArray(T[] a) {
        if (a.length < size()) a = Arrays.copyOf(a, size());
        int i = 0;
        for (E x : this) a[i++] = (T) x;
        if (i < a.length) a[i] = null;
        return a;
    }

    public String display() {
        StringBuilder s = new StringBuilder("[");
        for (E x : this) {
            if (s.length() > 1) s.append(", ");
            s.append(x);
        }
        return s.append(']').toString();
    }

    @SuppressWarnings("unchecked")
    private E[] heap = (E[]) new Object[8];

    private int size;

    public int size() {
        return size;
    }

    @SuppressWarnings("unchecked")
    private int compare(E x, E y) {
        return ((Comparable<? super E>) x).compareTo(y);
    }

    private void up(int i) {
        E x = heap[i];
        while (i > 0 && compare(x, heap[(i - 1) / 2]) < 0) {
            heap[i] = heap[(i - 1) / 2];
            i = (i - 1) / 2;
        }
        heap[i] = x;
    }

    private void down(int i) {
        E x = heap[i];
        while (2 * i + 1 < size) {
            int j = i * 2 + 1;
            if (j + 1 < size && compare(heap[j + 1], heap[j]) < 0) j++;
            if (compare(x, heap[j]) <= 0) break;
            heap[i] = heap[j];
            i = j;
        }
        heap[i] = x;
    }

    public boolean add(E x) {
        return offer(x);
    }

    public boolean offer(E x) {
        Objects.requireNonNull(x);
        if (size == heap.length) heap = Arrays.copyOf(heap, size * 2);
        heap[size] = x;
        up(size++);
        return true;
    }

    public E peek() {
        return heap[0];
    }

    public E element() {
        if (size == 0) throw new NoSuchElementException();
        return peek();
    }

    public E remove() {
        if (size == 0) throw new NoSuchElementException();
        return poll();
    }

    public E poll() {
        if (size == 0) return null;
        E x = heap[0];
        erase(0);
        return x;
    }

    private void erase(int i) {
        E x = heap[--size];
        heap[size] = null;
        if (i < size) {
            heap[i] = x;
            down(i);
            if (heap[i] == x) up(i);
        }
    }

    public boolean contains(Object x) {
        for (E e : this) if (Objects.equals(x, e)) return true;
        return false;
    }

    public boolean remove(Object x) {
        for (int i = 0; i < size; i++)
            if (Objects.equals(heap[i], x)) {
                erase(i);
                return true;
            }
        return false;
    }

    public void clear() {
        while (size > 0) heap[--size] = null;
    }

    public boolean removeAll(Collection<?> c) {
        return filter(c, false);
    }

    public boolean retainAll(Collection<?> c) {
        return filter(c, true);
    }

    private boolean filter(Collection<?> c, boolean keep) {
        int k = 0;
        for (int i = 0; i < size; i++) if (c.contains(heap[i]) == keep) heap[k++] = heap[i];
        if (k == size) return false;
        while (size > k) heap[--size] = null;
        for (int i = size / 2 - 1; i >= 0; i--) down(i);
        return true;
    }

    public Iterator<E> iterator() {
        return new Iterator<>() {
            int i;

            public boolean hasNext() {
                return i < size;
            }

            public E next() {
                if (!hasNext()) throw new NoSuchElementException();
                return heap[i++];
            }
        };
    }
}
