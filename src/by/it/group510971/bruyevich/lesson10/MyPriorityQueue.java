package by.it.group510971.bruyevich.lesson10;

import java.util.*;

public class MyPriorityQueue<E> implements Queue<E> {
    private Object[] heap = new Object[8];
    private int size;

    @SuppressWarnings("unchecked")
    private int cmp(Object a, Object b) {
        return ((Comparable<Object>) a).compareTo(b);
    }

    private void ensure() {
        if (size == heap.length) heap = Arrays.copyOf(heap, heap.length * 2);
    }

    private void siftUp(int i) {
        while (i > 0) {
            int p = (i - 1) / 2;
            if (cmp(heap[i], heap[p]) >= 0) break;
            Object t = heap[i];
            heap[i] = heap[p];
            heap[p] = t;
            i = p;
        }
    }

    private void siftDown(int i) {
        while (true) {
            int l = i * 2 + 1;
            if (l >= size) return;
            int r = l + 1, m = r < size && cmp(heap[r], heap[l]) < 0 ? r : l;
            if (cmp(heap[i], heap[m]) <= 0) return;
            Object t = heap[i];
            heap[i] = heap[m];
            heap[m] = t;
            i = m;
        }
    }

    @Override
    public String toString() {
        return Arrays.toString(Arrays.copyOf(heap, size));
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
    public boolean add(E e) {
        if (e == null) throw new NullPointerException();
        ensure();
        heap[size] = e;
        siftUp(size++);
        return true;
    }

    @Override
    public boolean offer(E e) {
        return add(e);
    }

    @SuppressWarnings("unchecked")
    @Override
    public E peek() {
        return size == 0 ? null : (E) heap[0];
    }

    @Override
    public E element() {
        E e = peek();
        if (e == null) throw new NoSuchElementException();
        return e;
    }

    @SuppressWarnings("unchecked")
    @Override
    public E poll() {
        if (size == 0) return null;
        E result = (E) heap[0];
        heap[0] = heap[--size];
        heap[size] = null;
        if (size > 0) siftDown(0);
        return result;
    }

    @Override
    public E remove() {
        E e = poll();
        if (e == null) throw new NoSuchElementException();
        return e;
    }

    @Override
    public boolean contains(Object o) {
        for (int i = 0; i < size; i++) if (Objects.equals(heap[i], o)) return true;
        return false;
    }

    @Override
    public boolean remove(Object o) {
        for (int i = 0; i < size; i++)
            if (Objects.equals(heap[i], o)) {
                heap[i] = heap[--size];
                heap[size] = null;
                if (i < size) {
                    if (i > 0 && cmp(heap[i], heap[(i - 1) / 2]) < 0) siftUp(i);
                    else siftDown(i);
                }
                return true;
            }
        return false;
    }

    @Override
    public void clear() {
        Arrays.fill(heap, 0, size, null);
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
                return (E) heap[i++];
            }

            public void remove() {
                if (last < 0) throw new IllegalStateException();
                MyPriorityQueue.this.remove(heap[last]);
                i = last;
                last = -1;
            }
        };
    }

    @Override
    public Object[] toArray() {
        return Arrays.copyOf(heap, size);
    }

    @SuppressWarnings("unchecked")
    @Override
    public <T> T[] toArray(T[] a) {
        if (a.length < size) a = (T[]) java.lang.reflect.Array.newInstance(a.getClass().getComponentType(), size);
        for (int i = 0; i < size; i++) a[i] = (T) heap[i];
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
        boolean changed = false;
        for (E e : c) {
            add(e);
            changed = true;
        }
        return changed;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        return filter(c, false);
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        return filter(c, true);
    }

    private boolean filter(Collection<?> c, boolean retain) {
        int old = size, w = 0;
        for (int i = 0; i < old; i++) {
            boolean has = c.contains(heap[i]);
            if (has == retain) heap[w++] = heap[i];
        }
        Arrays.fill(heap, w, old, null);
        size = w;
        for (int i = size / 2 - 1; i >= 0; i--) siftDown(i);
        return size != old;
    }
}
