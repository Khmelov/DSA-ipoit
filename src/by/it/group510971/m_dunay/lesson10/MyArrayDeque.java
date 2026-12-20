package by.it.group510971.m_dunay.lesson10;
import java.util.Collection;
import java.util.Deque;
import java.util.Iterator;
import java.util.NoSuchElementException;

public class MyArrayDeque<E> implements Deque<E> {
    private E[] elements;
    private int head;
    private int size;
    private static final int DEFAULT_CAPACITY = 10;

    @SuppressWarnings("unchecked")
    public MyArrayDeque() {
        elements = (E[]) new Object[DEFAULT_CAPACITY];
        head = 0;
        size = 0;
    }

    private void grow() {
        E[] newElements = (E[]) new Object[elements.length * 2];
        for (int i = 0; i < size; i++) {
            newElements[i] = elements[(head + i) % elements.length];
        }
        elements = newElements;
        head = 0;
    }

    @Override
    public void addFirst(E e) {
        if (size == elements.length) {
            E[] newElements = (E[]) new Object[elements.length * 2];
            for (int i = 0; i < size; i++) {
                newElements[i + 1] = elements[(head + i) % elements.length];
            }
            elements = newElements;
            head = 0;
            elements[0] = e;
            size++;
        } else {
            head = (head - 1 + elements.length) % elements.length;
            elements[head] = e;
            size++;
        }
    }

    @Override
    public void addLast(E e) {
        if (size == elements.length) {
            grow();
        }
        int index = (head + size) % elements.length;
        elements[index] = e;
        size++;
    }

    @Override
    public boolean add(E e) {
        addLast(e);
        return true;
    }

    @Override
    public E getFirst() {
        if (size == 0) throw new NoSuchElementException();
        return elements[head];
    }

    @Override
    public E getLast() {
        if (size == 0) throw new NoSuchElementException();
        return elements[(head + size - 1) % elements.length];
    }

    @Override
    public E element() {
        return getFirst();
    }

    @Override
    public E pollFirst() {
        if (size == 0) return null;
        E result = elements[head];
        elements[head] = null;
        head = (head + 1) % elements.length;
        size--;
        return result;
    }

    @Override
    public E pollLast() {
        if (size == 0) return null;
        int index = (head + size - 1) % elements.length;
        E result = elements[index];
        elements[index] = null;
        size--;
        return result;
    }

    @Override
    public E poll() {
        return pollFirst();
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public String toString() {
        if (size == 0) return "[]";
        String result = "[";
        for (int i = 0; i < size; i++) {
            result += elements[(head + i) % elements.length];
            if (i < size - 1) result += ", ";
        }
        result += "]";
        return result;
    }

    @Override
    public boolean offer(E e) {
        return add(e);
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

    @Override
    public E remove() {
        E e = poll();
        if (e == null) throw new NoSuchElementException();
        return e;
    }

    @Override
    public E removeFirst() {
        return remove();
    }

    @Override
    public E removeLast() {
        E e = pollLast();
        if (e == null) throw new NoSuchElementException();
        return e;
    }

    @Override
    public E peek() {
        return size == 0 ? null : getFirst();
    }

    @Override
    public E peekFirst() {
        return peek();
    }

    @Override
    public E peekLast() {
        return size == 0 ? null : getLast();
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
        for (int i = 0; i < size; i++) {
            E e = elements[(head + i) % elements.length];
            if (o == null ? e == null : o.equals(e)) return true;
        }
        return false;
    }

    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    @Override
    public Iterator<E> iterator() {
        return new Iterator<E>() {
            private int index = 0;

            @Override
            public boolean hasNext() {
                return index < size;
            }

            @Override
            public E next() {
                if (!hasNext()) throw new NoSuchElementException();
                E e = elements[(head + index) % elements.length];
                index++;
                return e;
            }

            @Override
            public void remove() {
                // не поддерживается
            }
        };
    }

    @Override
    public Iterator<E> descendingIterator() {
        return new Iterator<E>() {
            private int index = size - 1;

            @Override
            public boolean hasNext() {
                return index >= 0;
            }

            @Override
            public E next() {
                if (!hasNext()) throw new NoSuchElementException();
                E e = elements[(head + index) % elements.length];
                index--;
                return e;
            }

            @Override
            public void remove() {
                // не поддерживается
            }
        };
    }

    @Override
    public Object[] toArray() {
        Object[] result = new Object[size];
        for (int i = 0; i < size; i++) {
            result[i] = elements[(head + i) % elements.length];
        }
        return result;
    }

    @SuppressWarnings("unchecked")
    @Override
    public <T> T[] toArray(T[] a) {
        if (a.length < size) {
            return (T[]) toArray();
        }
        for (int i = 0; i < size; i++) {
            a[i] = (T) elements[(head + i) % elements.length];
        }
        if (a.length > size) a[size] = null;
        return a;
    }

    @Override
    public boolean containsAll(Collection<?> c) {
        for (Object o : c) {
            if (!contains(o)) return false;
        }
        return true;
    }

    @Override
    public boolean addAll(Collection<? extends E> c) {
        for (E e : c) add(e);
        return true;
    }

    @Override
    public boolean remove(Object o) {
        return removeFirstOccurrence(o);
    }

    @Override
    public boolean removeFirstOccurrence(Object o) {
        for (int i = 0; i < size; i++) {
            E e = elements[(head + i) % elements.length];
            if (o == null ? e == null : o.equals(e)) {
                for (int j = i; j < size - 1; j++) {
                    elements[(head + j) % elements.length] =
                            elements[(head + j + 1) % elements.length];
                }
                elements[(head + size - 1) % elements.length] = null;
                size--;
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean removeLastOccurrence(Object o) {
        for (int i = size - 1; i >= 0; i--) {
            E e = elements[(head + i) % elements.length];
            if (o == null ? e == null : o.equals(e)) {
                for (int j = i; j < size - 1; j++) {
                    elements[(head + j) % elements.length] =
                            elements[(head + j + 1) % elements.length];
                }
                elements[(head + size - 1) % elements.length] = null;
                size--;
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        boolean changed = false;
        for (Object o : c) {
            while (remove(o)) changed = true;
        }
        return changed;
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        boolean changed = false;
        for (int i = size - 1; i >= 0; i--) {
            E e = elements[(head + i) % elements.length];
            if (!c.contains(e)) {
                for (int j = i; j < size - 1; j++) {
                    elements[(head + j) % elements.length] =
                            elements[(head + j + 1) % elements.length];
                }
                elements[(head + size - 1) % elements.length] = null;
                size--;
                changed = true;
            }
        }
        return changed;
    }

    @Override
    public void clear() {
        for (int i = 0; i < size; i++) {
            elements[(head + i) % elements.length] = null;
        }
        head = 0;
        size = 0;
    }

    @Override
    public boolean equals(Object o) {
        if (o == this) return true;
        if (!(o instanceof Collection)) return false;
        Collection<?> other = (Collection<?>) o;
        if (other.size() != size) return false;
        Iterator<E> it1 = iterator();
        Iterator<?> it2 = other.iterator();
        while (it1.hasNext() && it2.hasNext()) {
            E e1 = it1.next();
            Object e2 = it2.next();
            if (e1 == null ? e2 != null : !e1.equals(e2)) return false;
        }
        return true;
    }

    @Override
    public int hashCode() {
        int h = 0;
        for (int i = 0; i < size; i++) {
            E e = elements[(head + i) % elements.length];
            h = 31 * h + (e == null ? 0 : e.hashCode());
        }
        return h;
    }
}