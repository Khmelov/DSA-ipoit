package by.it.group510972.gorodetskiy.lesson11;

import java.util.Arrays;
import java.util.ConcurrentModificationException;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Objects;

public class MyTreeSet<E> implements SetOperations<E> {
    private Object[] data = new Object[8];
    private int size, version;

    @SuppressWarnings("unchecked")
    private int index(Object value) {
        Comparable<Object> key = (Comparable<Object>) Objects.requireNonNull(value);
        int low = 0, high = size;
        while (low < high) {
            int middle = (low + high) >>> 1;
            int comparison = key.compareTo(data[middle]);
            if (comparison == 0) return middle;
            if (comparison < 0) high = middle; else low = middle + 1;
        }
        return ~low;
    }

    public int size() { return size; }
    public boolean contains(Object value) { return index(value) >= 0; }
    public String toString() { return contents(); }
    public boolean equals(Object other) { return sameElements(other); }
    public int hashCode() { return elementHash(); }

    public boolean add(E value) {
        int index = index(value);
        if (index >= 0) return false;
        index = ~index;
        if (size == data.length) data = Arrays.copyOf(data, size * 2);
        System.arraycopy(data, index, data, index + 1, size - index);
        data[index] = value;
        size++;
        version++;
        return true;
    }

    private void removeAt(int index) {
        System.arraycopy(data, index + 1, data, index, size - index - 1);
        data[--size] = null;
        version++;
    }

    public boolean remove(Object value) {
        int index = index(value);
        if (index < 0) return false;
        removeAt(index);
        return true;
    }

    public void clear() {
        Arrays.fill(data, 0, size, null);
        size = 0;
        version++;
    }

    public Iterator<E> iterator() {
        return new Iterator<>() {
            int cursor, last = -1, expected = version;
            public boolean hasNext() { return cursor < size; }
            @SuppressWarnings("unchecked")
            public E next() {
                if (expected != version) throw new ConcurrentModificationException();
                if (!hasNext()) throw new NoSuchElementException();
                return (E) data[last = cursor++];
            }
            public void remove() {
                if (expected != version) throw new ConcurrentModificationException();
                if (last < 0) throw new IllegalStateException();
                removeAt(last);
                cursor = last;
                last = -1;
                expected = version;
            }
        };
    }
}
