package by.it.group510972.gorodetskiy.lesson10;

import java.util.Deque;
import java.util.NoSuchElementException;
import java.util.Objects;

public interface DequeOperations<E> extends Deque<E>, QueueOperations<E> {
    default boolean add(E value) { return offer(value); }
    default E remove() { return removeFirst(); }
    default E element() { return getFirst(); }
    default boolean contains(Object value) { return QueueOperations.super.contains(value); }
    default boolean remove(Object value) { return removeFirstOccurrence(value); }
    default boolean addAll(java.util.Collection<? extends E> values) { return QueueOperations.super.addAll(values); }

    default boolean offer(E value) { return offerLast(value); }
    default boolean offerFirst(E value) { addFirst(value); return true; }
    default boolean offerLast(E value) { addLast(value); return true; }
    default void push(E value) { addFirst(value); }
    default E pop() { return removeFirst(); }
    default E poll() { return pollFirst(); }
    default E peek() { return peekFirst(); }

    private E required(E value) {
        if (value == null) throw new NoSuchElementException();
        return value;
    }

    default E getFirst() { return required(peekFirst()); }
    default E getLast() { return required(peekLast()); }
    default E removeFirst() { return required(pollFirst()); }
    default E removeLast() { return required(pollLast()); }
    default boolean removeFirstOccurrence(Object value) { return QueueOperations.super.remove(value); }

    default boolean removeLastOccurrence(Object value) {
        var iterator = descendingIterator();
        while (iterator.hasNext()) {
            if (Objects.equals(value, iterator.next())) {
                iterator.remove();
                return true;
            }
        }
        return false;
    }
}
