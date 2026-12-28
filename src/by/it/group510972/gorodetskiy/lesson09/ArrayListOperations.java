package by.it.group510972.gorodetskiy.lesson09;

import java.util.AbstractList;
import java.util.Arrays;
import java.util.Collection;
import java.util.ConcurrentModificationException;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.StringJoiner;

public interface ArrayListOperations<E> extends List<E> {
    final class Storage {
        private Object[] data = new Object[8];
        private int size;
        private int version;

        private void ensureCapacity(int needed) {
            if (needed > data.length) data = Arrays.copyOf(data, Math.max(needed, data.length * 2));
        }
    }

    Storage storage();

    default int size() { return storage().size; }
    default boolean isEmpty() { return size() == 0; }

    @SuppressWarnings("unchecked")
    default E get(int index) {
        return (E) storage().data[Objects.checkIndex(index, size())];
    }

    default E set(int index, E value) {
        E old = get(index);
        storage().data[index] = value;
        return old;
    }

    default boolean add(E value) {
        add(size(), value);
        return true;
    }

    default void add(int index, E value) {
        Storage s = storage();
        Objects.checkIndex(index, s.size + 1);
        s.ensureCapacity(s.size + 1);
        System.arraycopy(s.data, index, s.data, index + 1, s.size - index);
        s.data[index] = value;
        s.size++;
        s.version++;
    }

    default E remove(int index) {
        E old = get(index);
        Storage s = storage();
        System.arraycopy(s.data, index + 1, s.data, index, s.size - index - 1);
        s.data[--s.size] = null;
        s.version++;
        return old;
    }

    default boolean remove(Object value) {
        int index = indexOf(value);
        if (index < 0) return false;
        remove(index);
        return true;
    }

    default void clear() {
        Storage s = storage();
        Arrays.fill(s.data, 0, s.size, null);
        s.size = 0;
        s.version++;
    }

    default int indexOf(Object value) {
        for (int i = 0; i < size(); i++) if (Objects.equals(value, storage().data[i])) return i;
        return -1;
    }

    default int lastIndexOf(Object value) {
        for (int i = size() - 1; i >= 0; i--) if (Objects.equals(value, storage().data[i])) return i;
        return -1;
    }

    default boolean contains(Object value) { return indexOf(value) >= 0; }

    default boolean containsAll(Collection<?> values) {
        for (Object value : values) if (!contains(value)) return false;
        return true;
    }

    default boolean addAll(Collection<? extends E> values) { return addAll(size(), values); }

    default boolean addAll(int index, Collection<? extends E> values) {
        Storage s = storage();
        Objects.checkIndex(index, s.size + 1);
        Object[] added = values.toArray();
        if (added.length == 0) return false;
        s.ensureCapacity(s.size + added.length);
        System.arraycopy(s.data, index, s.data, index + added.length, s.size - index);
        System.arraycopy(added, 0, s.data, index, added.length);
        s.size += added.length;
        s.version++;
        return true;
    }

    default boolean removeAll(Collection<?> values) {
        Objects.requireNonNull(values);
        return removeIf(values::contains);
    }

    default boolean retainAll(Collection<?> values) {
        Objects.requireNonNull(values);
        return removeIf(value -> !values.contains(value));
    }

    default Object[] toArray() { return Arrays.copyOf(storage().data, size()); }

    @SuppressWarnings("unchecked")
    default <T> T[] toArray(T[] result) {
        if (result.length < size()) return (T[]) Arrays.copyOf(storage().data, size(), result.getClass());
        System.arraycopy(storage().data, 0, result, 0, size());
        if (result.length > size()) result[size()] = null;
        return result;
    }

    default Iterator<E> iterator() { return listIterator(); }
    default ListIterator<E> listIterator() { return listIterator(0); }

    default ListIterator<E> listIterator(int index) {
        Objects.checkIndex(index, size() + 1);
        return new ListIterator<>() {
            int cursor = index, last = -1, expected = storage().version;

            private void checkVersion() {
                if (expected != storage().version) throw new ConcurrentModificationException();
            }

            public boolean hasNext() { return cursor < size(); }
            public boolean hasPrevious() { return cursor > 0; }
            public int nextIndex() { return cursor; }
            public int previousIndex() { return cursor - 1; }

            public E next() {
                checkVersion();
                if (!hasNext()) throw new NoSuchElementException();
                return get(last = cursor++);
            }

            public E previous() {
                checkVersion();
                if (!hasPrevious()) throw new NoSuchElementException();
                return get(last = --cursor);
            }

            public void remove() {
                checkVersion();
                if (last < 0) throw new IllegalStateException();
                ArrayListOperations.this.remove(last);
                cursor = last;
                last = -1;
                expected = storage().version;
            }

            public void set(E value) {
                checkVersion();
                if (last < 0) throw new IllegalStateException();
                ArrayListOperations.this.set(last, value);
            }

            public void add(E value) {
                checkVersion();
                ArrayListOperations.this.add(cursor++, value);
                last = -1;
                expected = storage().version;
            }
        };
    }

    default List<E> subList(int from, int to) {
        Objects.checkFromToIndex(from, to, size());
        return new AbstractList<>() {
            int length = to - from, expected = storage().version;

            public int size() {
                if (expected != storage().version) throw new ConcurrentModificationException();
                return length;
            }

            public E get(int index) { return ArrayListOperations.this.get(from + Objects.checkIndex(index, size())); }
            public E set(int index, E value) {
                return ArrayListOperations.this.set(from + Objects.checkIndex(index, size()), value);
            }
            public void add(int index, E value) {
                ArrayListOperations.this.add(from + Objects.checkIndex(index, size() + 1), value);
                length++;
                expected = storage().version;
                modCount++;
            }
            public E remove(int index) {
                E value = ArrayListOperations.this.remove(from + Objects.checkIndex(index, size()));
                length--;
                expected = storage().version;
                modCount++;
                return value;
            }
        };
    }

    default String contents() {
        StringJoiner text = new StringJoiner(", ", "[", "]");
        for (E value : this) text.add(value == this ? "(this Collection)" : String.valueOf(value));
        return text.toString();
    }

    default boolean sameElements(Object other) {
        if (other == this) return true;
        if (!(other instanceof List<?> list) || size() != list.size()) return false;
        Iterator<?> values = list.iterator();
        for (E value : this) if (!Objects.equals(value, values.next())) return false;
        return true;
    }

    default int elementHash() {
        int hash = 1;
        for (E value : this) hash = 31 * hash + Objects.hashCode(value);
        return hash;
    }
}
