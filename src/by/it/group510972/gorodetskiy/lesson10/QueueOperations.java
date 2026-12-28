package by.it.group510972.gorodetskiy.lesson10;

import java.util.ArrayList;
import java.util.Collection;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Queue;
import java.util.StringJoiner;

public interface QueueOperations<E> extends Queue<E> {
    default boolean add(E value) { return offer(value); }
    default boolean isEmpty() { return size() == 0; }

    default E remove() {
        E value = poll();
        if (value == null) throw new NoSuchElementException();
        return value;
    }

    default E element() {
        E value = peek();
        if (value == null) throw new NoSuchElementException();
        return value;
    }

    default boolean contains(Object value) {
        for (E item : this) if (Objects.equals(value, item)) return true;
        return false;
    }

    default boolean remove(Object value) {
        var iterator = iterator();
        while (iterator.hasNext()) {
            if (Objects.equals(value, iterator.next())) {
                iterator.remove();
                return true;
            }
        }
        return false;
    }

    default boolean containsAll(Collection<?> values) {
        for (Object value : values) if (!contains(value)) return false;
        return true;
    }

    default boolean addAll(Collection<? extends E> values) {
        if (values == this) throw new IllegalArgumentException();
        boolean changed = false;
        for (E value : values) changed |= add(value);
        return changed;
    }

    default boolean removeAll(Collection<?> values) {
        Objects.requireNonNull(values);
        return removeIf(values::contains);
    }

    default boolean retainAll(Collection<?> values) {
        Objects.requireNonNull(values);
        return removeIf(value -> !values.contains(value));
    }

    default void clear() { while (poll() != null) {} }

    private ArrayList<E> elements() {
        ArrayList<E> result = new ArrayList<>(size());
        for (E value : this) result.add(value);
        return result;
    }

    default Object[] toArray() { return elements().toArray(); }
    default <T> T[] toArray(T[] array) { return elements().toArray(array); }

    default String contents() {
        StringJoiner text = new StringJoiner(", ", "[", "]");
        for (E value : this) text.add(value == this ? "(this Collection)" : String.valueOf(value));
        return text.toString();
    }
}
