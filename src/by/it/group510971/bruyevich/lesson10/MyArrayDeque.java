package by.it.group510971.bruyevich.lesson10;

import java.util.*;

public class MyArrayDeque<E> implements Deque<E> {
    private Object[] data = new Object[8];
    private int head, size;

    private int index(int i) {
        return (head + i) % data.length;
    }

    private void grow() {
        Object[] n = new Object[data.length * 2];
        for (int i = 0; i < size; i++) n[i] = data[index(i)];
        data = n;
        head = 0;
    }

    @Override
    public String toString() {
        StringJoiner j = new StringJoiner(", ", "[", "]");
        for (int i = 0; i < size; i++) j.add(String.valueOf(data[index(i)]));
        return j.toString();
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
    public void addFirst(E e) {
        if (e == null) throw new NullPointerException();
        if (size == data.length) grow();
        head = (head - 1 + data.length) % data.length;
        data[head] = e;
        size++;
    }

    @Override
    public void addLast(E e) {
        if (e == null) throw new NullPointerException();
        if (size == data.length) grow();
        data[index(size++)] = e;
    }

    @Override
    public boolean add(E e) {
        addLast(e);
        return true;
    }

    @Override
    public boolean offer(E e) {
        return offerLast(e);
    }

    @Override
    public boolean offerFirst(E e) {
        addFirst(e);
        return true;
    }

    @Override
    public boolean offerLast(E e) {
        addLast(e);
        return true;
    }

    @SuppressWarnings("unchecked")
    @Override
    public E getFirst() {
        if (size == 0) throw new NoSuchElementException();
        return (E) data[head];
    }

    @SuppressWarnings("unchecked")
    @Override
    public E getLast() {
        if (size == 0) throw new NoSuchElementException();
        return (E) data[index(size - 1)];
    }

    @Override
    public E element() {
        return getFirst();
    }

    @Override
    public E peek() {
        return peekFirst();
    }

    @Override
    public E peekFirst() {
        return size == 0 ? null : getFirst();
    }

    @Override
    public E peekLast() {
        return size == 0 ? null : getLast();
    }

    @SuppressWarnings("unchecked")
    @Override
    public E pollFirst() {
        if (size == 0) return null;
        E x = (E) data[head];
        data[head] = null;
        head = (head + 1) % data.length;
        size--;
        return x;
    }

    @SuppressWarnings("unchecked")
    @Override
    public E pollLast() {
        if (size == 0) return null;
        int i = index(size - 1);
        E x = (E) data[i];
        data[i] = null;
        size--;
        return x;
    }

    @Override
    public E poll() {
        return pollFirst();
    }

    @Override
    public E remove() {
        E x = pollFirst();
        if (x == null) throw new NoSuchElementException();
        return x;
    }

    @Override
    public E removeFirst() {
        return remove();
    }

    @Override
    public E removeLast() {
        E x = pollLast();
        if (x == null) throw new NoSuchElementException();
        return x;
    }

    @Override
    public void push(E e) {
        addFirst(e);
    }

    @Override
    public E pop() {
        return removeFirst();
    }

    @Override
    public boolean contains(Object o) {
        for (E e : this) if (Objects.equals(e, o)) return true;
        return false;
    }

    @Override
    public boolean remove(Object o) {
        Iterator<E> it = iterator();
        while (it.hasNext()) if (Objects.equals(it.next(), o)) {
            it.remove();
            return true;
        }
        return false;
    }

    @Override
    public boolean removeFirstOccurrence(Object o) {
        return remove(o);
    }

    @Override
    public boolean removeLastOccurrence(Object o) {
        Iterator<E> it = descendingIterator();
        while (it.hasNext()) if (Objects.equals(it.next(), o)) {
            it.remove();
            return true;
        }
        return false;
    }

    @Override
    public Iterator<E> iterator() {
        return new DequeIterator(false);
    }

    @Override
    public Iterator<E> descendingIterator() {
        return new DequeIterator(true);
    }

    private class DequeIterator implements Iterator<E> {
        int cursor, last = -1;
        final boolean reverse;

        DequeIterator(boolean r) {
            reverse = r;
            cursor = r ? size - 1 : 0;
        }

        public boolean hasNext() {
            return reverse ? cursor >= 0 : cursor < size;
        }

        @SuppressWarnings("unchecked")
        public E next() {
            if (!hasNext()) throw new NoSuchElementException();
            last = cursor;
            E x = (E) data[index(cursor)];
            cursor += reverse ? -1 : 1;
            return x;
        }

        public void remove() {
            if (last < 0) throw new IllegalStateException();
            MyArrayDeque.this.removeAt(last);
            if (!reverse) cursor--;
            last = -1;
        }
    }

    private void removeAt(int pos) {
        for (int i = pos; i < size - 1; i++) data[index(i)] = data[index(i + 1)];
        data[index(--size)] = null;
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
            addLast(e);
            changed = true;
        }
        return changed;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        boolean changed = false;
        Iterator<E> it = iterator();
        while (it.hasNext()) if (c.contains(it.next())) {
            it.remove();
            changed = true;
        }
        return changed;
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        boolean changed = false;
        Iterator<E> it = iterator();
        while (it.hasNext()) if (!c.contains(it.next())) {
            it.remove();
            changed = true;
        }
        return changed;
    }

    @Override
    public void clear() {
        while (pollFirst() != null) {
        }
    }

    @SuppressWarnings("unchecked")
    @Override
    public <T> T[] toArray(T[] a) {
        if (a.length < size) a = (T[]) java.lang.reflect.Array.newInstance(a.getClass().getComponentType(), size);
        for (int i = 0; i < size; i++) a[i] = (T) data[index(i)];
        if (a.length > size) a[size] = null;
        return a;
    }

    @Override
    public Object[] toArray() {
        Object[] a = new Object[size];
        for (int i = 0; i < size; i++) a[i] = data[index(i)];
        return a;
    }
}
