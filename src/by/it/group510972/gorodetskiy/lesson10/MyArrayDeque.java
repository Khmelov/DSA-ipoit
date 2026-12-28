package by.it.group510972.gorodetskiy.lesson10;

import java.util.ConcurrentModificationException;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Objects;

public class MyArrayDeque<E> implements DequeOperations<E> {
    @SuppressWarnings("unchecked")
    private E[] data = (E[]) new Object[8];
    private int head, size, version;

    private int slot(int index) { return (head + index) & (data.length - 1); }

    @SuppressWarnings("unchecked")
    private void grow() {
        if (size != data.length) return;
        E[] expanded = (E[]) new Object[data.length * 2];
        for (int i = 0; i < size; i++) expanded[i] = data[slot(i)];
        data = expanded;
        head = 0;
    }

    public int size() { return size; }
    public String toString() { return contents(); }

    public void addFirst(E value) {
        Objects.requireNonNull(value);
        grow();
        head = slot(-1);
        data[head] = value;
        size++;
        version++;
    }

    public void addLast(E value) {
        Objects.requireNonNull(value);
        grow();
        data[slot(size++)] = value;
        version++;
    }

    public E peekFirst() { return size == 0 ? null : data[head]; }
    public E peekLast() { return size == 0 ? null : data[slot(size - 1)]; }

    private E removeAt(int index) {
        E value = data[slot(index)];
        if (index < size / 2) {
            for (int i = index; i > 0; i--) data[slot(i)] = data[slot(i - 1)];
            data[head] = null;
            head = slot(1);
        } else {
            for (int i = index; i < size - 1; i++) data[slot(i)] = data[slot(i + 1)];
            data[slot(size - 1)] = null;
        }
        size--;
        version++;
        return value;
    }

    public E pollFirst() { return size == 0 ? null : removeAt(0); }
    public E pollLast() { return size == 0 ? null : removeAt(size - 1); }
    public Iterator<E> iterator() { return iterator(false); }
    public Iterator<E> descendingIterator() { return iterator(true); }

    private Iterator<E> iterator(boolean reverse) {
        return new Iterator<>() {
            int cursor = reverse ? size - 1 : 0, last = -1, expected = version;
            public boolean hasNext() { return reverse ? cursor >= 0 : cursor < size; }
            public E next() {
                if (expected != version) throw new ConcurrentModificationException();
                if (!hasNext()) throw new NoSuchElementException();
                last = cursor;
                cursor += reverse ? -1 : 1;
                return data[slot(last)];
            }
            public void remove() {
                if (expected != version) throw new ConcurrentModificationException();
                if (last < 0) throw new IllegalStateException();
                removeAt(last);
                if (!reverse) cursor--;
                last = -1;
                expected = version;
            }
        };
    }
}
