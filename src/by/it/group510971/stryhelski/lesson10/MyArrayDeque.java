package by.it.group510971.stryhelski.lesson10;

import java.util.*;

public class MyArrayDeque<E> implements DequeOps<E> {
    public String toString() {
        return display();
    }

    public Iterator<E> iterator() {
        return iterate(false);
    }

    public Iterator<E> descendingIterator() {
        return iterate(true);
    }

    @SuppressWarnings("unchecked")
    private E[] items = (E[]) new Object[8];

    private int head, size;

    public int size() {
        return size;
    }

    private int index(int i) {
        return (head + i) % items.length;
    }

    @SuppressWarnings("unchecked")
    private void grow() {
        if (size < items.length) return;
        E[] next = (E[]) new Object[size * 2];
        for (int i = 0; i < size; i++) next[i] = items[index(i)];
        items = next;
        head = 0;
    }

    public void addFirst(E x) {
        Objects.requireNonNull(x);
        grow();
        head = index(items.length - 1);
        items[head] = x;
        size++;
    }

    public void addLast(E x) {
        Objects.requireNonNull(x);
        grow();
        items[index(size++)] = x;
    }

    public E peekFirst() {
        return items[head];
    }

    public E peekLast() {
        return size == 0 ? null : items[index(size - 1)];
    }

    public E pollFirst() {
        if (size == 0) return null;
        E x = items[head];
        items[head] = null;
        head = index(1);
        size--;
        return x;
    }

    public E pollLast() {
        if (size == 0) return null;
        E x = peekLast();
        items[index(--size)] = null;
        return x;
    }

    private Iterator<E> iterate(boolean reverse) {
        return new Iterator<>() {
            int cursor = reverse ? size - 1 : 0, last = -1;

            public boolean hasNext() {
                return cursor >= 0 && cursor < size;
            }

            public E next() {
                if (!hasNext()) throw new NoSuchElementException();
                last = cursor;
                cursor += reverse ? -1 : 1;
                return items[index(last)];
            }

            public void remove() {
                if (last < 0) throw new IllegalStateException();
                for (int i = last; i < size - 1; i++) items[index(i)] = items[index(i + 1)];
                pollLast();
                if (!reverse) cursor--;
                last = -1;
            }
        };
    }
}
