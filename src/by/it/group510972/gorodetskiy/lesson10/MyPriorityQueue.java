package by.it.group510972.gorodetskiy.lesson10;

import java.util.Arrays;
import java.util.Collection;
import java.util.ConcurrentModificationException;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.function.Predicate;

public class MyPriorityQueue<E> implements QueueOperations<E> {
    @SuppressWarnings("unchecked")
    private E[] data = (E[]) new Object[8];
    private int size, version;

    public int size() { return size; }
    public String toString() { return contents(); }
    public E peek() { return size == 0 ? null : data[0]; }

    @SuppressWarnings("unchecked")
    private int compare(E left, E right) { return ((Comparable<? super E>) left).compareTo(right); }

    private void siftUp(int index, E value) {
        while (index > 0) {
            int parent = (index - 1) / 2;
            if (compare(value, data[parent]) >= 0) break;
            data[index] = data[parent];
            index = parent;
        }
        data[index] = value;
    }

    private int siftDown(int index, E value) {
        while (index < size / 2) {
            int child = 2 * index + 1;
            if (child + 1 < size && compare(data[child + 1], data[child]) < 0) child++;
            if (compare(value, data[child]) <= 0) break;
            data[index] = data[child];
            index = child;
        }
        data[index] = value;
        return index;
    }

    public boolean offer(E value) {
        Objects.requireNonNull(value);
        if (!(value instanceof Comparable<?>)) throw new ClassCastException();
        if (size == data.length) data = Arrays.copyOf(data, data.length * 2);
        siftUp(size, value);
        size++;
        version++;
        return true;
    }

    private E removeAt(int index) {
        E value = data[index], moved = data[--size];
        data[size] = null;
        if (index != size && siftDown(index, moved) == index) siftUp(index, moved);
        version++;
        return value;
    }

    public E poll() { return size == 0 ? null : removeAt(0); }

    public boolean remove(Object value) {
        for (int i = 0; i < size; i++) {
            if (Objects.equals(value, data[i])) {
                removeAt(i);
                return true;
            }
        }
        return false;
    }

    public void clear() {
        Arrays.fill(data, 0, size, null);
        size = 0;
        version++;
    }

    public boolean removeIf(Predicate<? super E> predicate) {
        Objects.requireNonNull(predicate);
        boolean[] removed = new boolean[size];
        int kept = 0, expected = version;
        for (int i = 0; i < removed.length; i++) {
            removed[i] = predicate.test(data[i]);
            if (expected != version) throw new ConcurrentModificationException();
            if (!removed[i]) kept++;
        }
        if (kept == size) return false;
        for (int i = 0, j = 0; i < size; i++) if (!removed[i]) data[j++] = data[i];
        Arrays.fill(data, kept, size, null);
        size = kept;
        for (int i = size / 2 - 1; i >= 0; i--) siftDown(i, data[i]);
        version++;
        return true;
    }

    public Iterator<E> iterator() {
        return new Iterator<>() {
            final Object[] order = Arrays.copyOf(data, size);
            int cursor, expected = version;
            boolean removable;

            public boolean hasNext() { return cursor < order.length; }
            @SuppressWarnings("unchecked")
            public E next() {
                if (expected != version) throw new ConcurrentModificationException();
                if (!hasNext()) throw new NoSuchElementException();
                removable = true;
                return (E) order[cursor++];
            }
            public void remove() {
                if (expected != version) throw new ConcurrentModificationException();
                if (!removable) throw new IllegalStateException();
                Object value = order[cursor - 1];
                for (int i = 0; i < size; i++) if (data[i] == value) {
                    removeAt(i);
                    break;
                }
                expected = version;
                removable = false;
            }
        };
    }
}
