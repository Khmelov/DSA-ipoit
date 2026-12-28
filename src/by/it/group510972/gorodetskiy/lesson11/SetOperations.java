package by.it.group510972.gorodetskiy.lesson11;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Objects;
import java.util.Set;
import java.util.StringJoiner;

public interface SetOperations<E> extends Set<E> {
    default boolean isEmpty() { return size() == 0; }

    default boolean containsAll(Collection<?> values) {
        for (Object value : values) if (!contains(value)) return false;
        return true;
    }

    default boolean addAll(Collection<? extends E> values) {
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

    default boolean sameElements(Object other) {
        if (other == this) return true;
        if (!(other instanceof Set<?> set) || size() != set.size()) return false;
        try {
            return containsAll(set);
        } catch (ClassCastException | NullPointerException ignored) {
            return false;
        }
    }

    default int elementHash() {
        int hash = 0;
        for (E value : this) hash += Objects.hashCode(value);
        return hash;
    }
}
