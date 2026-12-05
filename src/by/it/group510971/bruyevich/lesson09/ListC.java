package by.it.group510971.bruyevich.lesson09;

import java.util.*;

public class ListC<E> implements List<E> {

    //Создайте аналог списка БЕЗ использования других классов СТАНДАРТНОЙ БИБЛИОТЕКИ

    /// //////////////////////////////////////////////////////////////////////
    /// //////////////////////////////////////////////////////////////////////
    /// ///               Обязательные к реализации методы             ///////
    /// //////////////////////////////////////////////////////////////////////
    /// //////////////////////////////////////////////////////////////////////
    private Object[] data = new Object[8];
    private int size;
    private int modCount;

    private void range(int i) {
        if (i < 0 || i >= size) throw new IndexOutOfBoundsException(i);
    }

    private void position(int i) {
        if (i < 0 || i > size) throw new IndexOutOfBoundsException(i);
    }

    private void capacity(int n) {
        if (n > data.length) data = Arrays.copyOf(data, Math.max(n, data.length * 2));
    }

    @Override
    public String toString() {
        StringJoiner j = new StringJoiner(", ", "[", "]");
        for (int i = 0; i < size; i++) j.add(String.valueOf(data[i]));
        return j.toString();
    }

    @Override
    public boolean add(E e) {
        capacity(size + 1);
        data[size++] = e;
        modCount++;
        return true;
    }

    @SuppressWarnings("unchecked")
    @Override
    public E remove(int i) {
        range(i);
        E old = (E) data[i];
        System.arraycopy(data, i + 1, data, i, size - i - 1);
        data[--size] = null;
        modCount++;
        return old;
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public void add(int i, E e) {
        position(i);
        capacity(size + 1);
        System.arraycopy(data, i, data, i + 1, size - i);
        data[i] = e;
        size++;
        modCount++;
    }

    @Override
    public boolean remove(Object o) {
        int i = indexOf(o);
        if (i < 0) return false;
        remove(i);
        return true;
    }

    @SuppressWarnings("unchecked")
    @Override
    public E set(int i, E e) {
        range(i);
        E old = (E) data[i];
        data[i] = e;
        return old;
    }

    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    @Override
    public void clear() {
        Arrays.fill(data, 0, size, null);
        size = 0;
        modCount++;
    }

    @Override
    public int indexOf(Object o) {
        for (int i = 0; i < size; i++) if (Objects.equals(data[i], o)) return i;
        return -1;
    }

    @SuppressWarnings("unchecked")
    @Override
    public E get(int i) {
        range(i);
        return (E) data[i];
    }

    @Override
    public boolean contains(Object o) {
        return indexOf(o) >= 0;
    }

    @Override
    public int lastIndexOf(Object o) {
        for (int i = size - 1; i >= 0; i--) if (Objects.equals(data[i], o)) return i;
        return -1;
    }

    @Override
    public boolean containsAll(Collection<?> c) {
        for (Object x : c) if (!contains(x)) return false;
        return true;
    }

    @Override
    public boolean addAll(Collection<? extends E> c) {
        return addAll(size, c);
    }

    @Override
    public boolean addAll(int i, Collection<? extends E> c) {
        position(i);
        Object[] a = c.toArray();
        if (a.length == 0) return false;
        capacity(size + a.length);
        System.arraycopy(data, i, data, i + a.length, size - i);
        System.arraycopy(a, 0, data, i, a.length);
        size += a.length;
        modCount++;
        return true;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        boolean changed = false;
        for (int i = size - 1; i >= 0; i--)
            if (c.contains(data[i])) {
                remove(i);
                changed = true;
            }
        return changed;
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        boolean changed = false;
        for (int i = size - 1; i >= 0; i--)
            if (!c.contains(data[i])) {
                remove(i);
                changed = true;
            }
        return changed;
    }

    /// //////////////////////////////////////////////////////////////////////
    /// //////////////////////////////////////////////////////////////////////
    /// ///               Опциональные к реализации методы             ///////
    /// //////////////////////////////////////////////////////////////////////
    /// //////////////////////////////////////////////////////////////////////
    @Override
    public List<E> subList(int from, int to) {
        if (from < 0 || to > size || from > to) throw new IndexOutOfBoundsException();
        ListC<E> out = new ListC<>();
        for (int i = from; i < to; i++) out.add(get(i));
        return out;
    }

    @Override
    public ListIterator<E> listIterator(int index) {
        position(index);
        return new ListIterator<>() {
            int cursor = index, last = -1, expected = modCount;

            private void check() {
                if (expected != modCount) throw new ConcurrentModificationException();
            }

            public boolean hasNext() {
                check();
                return cursor < size;
            }

            public E next() {
                check();
                if (!hasNext()) throw new NoSuchElementException();
                last = cursor;
                return get(cursor++);
            }

            public boolean hasPrevious() {
                check();
                return cursor > 0;
            }

            public E previous() {
                check();
                if (!hasPrevious()) throw new NoSuchElementException();
                last = --cursor;
                return get(cursor);
            }

            public int nextIndex() {
                return cursor;
            }

            public int previousIndex() {
                return cursor - 1;
            }

            public void remove() {
                check();
                if (last < 0) throw new IllegalStateException();
                ListC.this.remove(last);
                if (last < cursor) cursor--;
                last = -1;
                expected = modCount;
            }

            public void set(E e) {
                check();
                if (last < 0) throw new IllegalStateException();
                ListC.this.set(last, e);
            }

            public void add(E e) {
                check();
                ListC.this.add(cursor++, e);
                last = -1;
                expected = modCount;
            }
        };
    }

    @Override
    public ListIterator<E> listIterator() {
        return listIterator(0);
    }

    @SuppressWarnings("unchecked")
    @Override
    public <T> T[] toArray(T[] a) {
        if (a.length < size) a = (T[]) java.lang.reflect.Array.newInstance(a.getClass().getComponentType(), size);
        for (int i = 0; i < size; i++) a[i] = (T) data[i];
        if (a.length > size) a[size] = null;
        return a;
    }

    @Override
    public Object[] toArray() {
        return Arrays.copyOf(data, size);
    }

    /// //////////////////////////////////////////////////////////////////////
    /// //////////////////////////////////////////////////////////////////////
    /// /////        Эти методы имплементировать необязательно    ////////////
    /// /////        но они будут нужны для корректной отладки    ////////////
    /// //////////////////////////////////////////////////////////////////////
    /// //////////////////////////////////////////////////////////////////////
    @Override
    public Iterator<E> iterator() {
        return listIterator();
    }
}
