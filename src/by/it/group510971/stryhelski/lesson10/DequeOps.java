package by.it.group510971.stryhelski.lesson10;

import java.util.*;

public interface DequeOps<E> extends Deque<E> {
    default boolean isEmpty() {
        return size() == 0;
    }

    default boolean containsAll(Collection<?> c) {
        for (Object x : c) if (!contains(x)) return false;
        return true;
    }

    default boolean addAll(Collection<? extends E> c) {
        boolean changed = false;
        for (E x : c) changed |= add(x);
        return changed;
    }

    default Object[] toArray() {
        return toArray(new Object[size()]);
    }

    @SuppressWarnings("unchecked")
    default <T> T[] toArray(T[] a) {
        if (a.length < size()) a = Arrays.copyOf(a, size());
        int i = 0;
        for (E x : this) a[i++] = (T) x;
        if (i < a.length) a[i] = null;
        return a;
    }

    default String display() {
        StringBuilder s = new StringBuilder("[");
        for (E x : this) {
            if (s.length() > 1) s.append(", ");
            s.append(x);
        }
        return s.append(']').toString();
    }

    default boolean retainAll(Collection<?> c) {
        return removeIf(x -> !c.contains(x));
    }

    default boolean removeAll(Collection<?> c) {
        return removeIf(c::contains);
    }

    default boolean add(E x) {
        addLast(x);
        return true;
    }

    default boolean offer(E x) {
        return add(x);
    }

    default boolean offerFirst(E x) {
        addFirst(x);
        return true;
    }

    default boolean offerLast(E x) {
        return add(x);
    }

    default E element() {
        return getFirst();
    }

    default E peek() {
        return peekFirst();
    }

    default E poll() {
        return pollFirst();
    }

    default E remove() {
        return removeFirst();
    }

    default E pop() {
        return removeFirst();
    }

    default void push(E x) {
        addFirst(x);
    }

    default E getFirst() {
        if (isEmpty()) throw new NoSuchElementException();
        return peekFirst();
    }

    default E getLast() {
        if (isEmpty()) throw new NoSuchElementException();
        return peekLast();
    }

    default E removeFirst() {
        if (isEmpty()) throw new NoSuchElementException();
        return pollFirst();
    }

    default E removeLast() {
        if (isEmpty()) throw new NoSuchElementException();
        return pollLast();
    }

    default void clear() {
        while (!isEmpty()) pollLast();
    }

    default boolean contains(Object x) {
        for (E e : this) if (Objects.equals(e, x)) return true;
        return false;
    }

    default boolean remove(Object x) {
        return removeFirstOccurrence(x);
    }

    default boolean removeFirstOccurrence(Object x) {
        return erase(iterator(), x);
    }

    default boolean removeLastOccurrence(Object x) {
        return erase(descendingIterator(), x);
    }

    private boolean erase(Iterator<E> it, Object x) {
        while (it.hasNext())
            if (Objects.equals(it.next(), x)) {
                it.remove();
                return true;
            }
        return false;
    }
}
