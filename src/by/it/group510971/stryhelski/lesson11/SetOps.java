package by.it.group510971.stryhelski.lesson11;

import java.util.*;

public interface SetOps<E> extends Set<E> {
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

    @Override
    default boolean removeIf(java.util.function.Predicate<? super E> test) {
        boolean changed = false;
        for (E x : this) if (test.test(x)) changed |= remove(x);
        return changed;
    }
}
