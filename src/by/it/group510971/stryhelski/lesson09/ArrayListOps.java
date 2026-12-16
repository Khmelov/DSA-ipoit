package by.it.group510971.stryhelski.lesson09;

import java.util.*;

public interface ArrayListOps<E> extends List<E> {
    default boolean isEmpty() {
        return size() == 0;
    }

    default boolean containsAll(Collection<?> c) {
        for (Object x : c) if (!contains(x)) return false;
        return true;
    }

    default boolean addAll(Collection<? extends E> c) {
        return addAll(size(), c);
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
        add(size(), x);
        return true;
    }

    default boolean remove(Object x) {
        int i = indexOf(x);
        if (i < 0) return false;
        remove(i);
        return true;
    }

    default boolean contains(Object x) {
        return indexOf(x) >= 0;
    }

    default int indexOf(Object x) {
        for (int i = 0; i < size(); i++) if (Objects.equals(get(i), x)) return i;
        return -1;
    }

    default int lastIndexOf(Object x) {
        for (int i = size() - 1; i >= 0; i--) if (Objects.equals(get(i), x)) return i;
        return -1;
    }

    @SuppressWarnings("unchecked")
    default boolean addAll(int i, Collection<? extends E> c) {
        Objects.checkIndex(i, size() + 1);
        Object[] items = c.toArray();
        for (Object x : items) add(i++, (E) x);
        return items.length > 0;
    }

    default Iterator<E> iterator() {
        return listIterator();
    }

    default ListIterator<E> listIterator() {
        return listIterator(0);
    }

    default ListIterator<E> listIterator(int start) {
        Objects.checkIndex(start, size() + 1);
        return new ListIterator<>() {
            int cursor = start, last = -1;

            public boolean hasNext() {
                return cursor < size();
            }

            public boolean hasPrevious() {
                return cursor > 0;
            }

            public int nextIndex() {
                return cursor;
            }

            public int previousIndex() {
                return cursor - 1;
            }

            public E next() {
                if (!hasNext()) throw new NoSuchElementException();
                return get(last = cursor++);
            }

            public E previous() {
                if (!hasPrevious()) throw new NoSuchElementException();
                return get(last = --cursor);
            }

            public void remove() {
                if (last < 0) throw new IllegalStateException();
                ArrayListOps.this.remove(last);
                if (last < cursor) cursor--;
                last = -1;
            }

            public void set(E x) {
                if (last < 0) throw new IllegalStateException();
                ArrayListOps.this.set(last, x);
            }

            public void add(E x) {
                ArrayListOps.this.add(cursor++, x);
                last = -1;
            }
        };
    }

    default List<E> subList(int from, int to) {
        throw new UnsupportedOperationException();
    }
}
