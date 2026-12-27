package by.it.group510971.krivoshey.lesson09;

import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;
import java.util.NoSuchElementException;

//список на основе динамического массива с групповыми операциями
@SuppressWarnings("unchecked")
public class ListC<E> implements List<E> {

    private E[] items = (E[]) new Object[10];
    private int size = 0;

    /////////////////////////////////////////////////////////////////////////
    //////  Обязательные к реализации методы
    /////////////////////////////////////////////////////////////////////////

    @Override
    public String toString() {
        StringBuilder out = new StringBuilder("[");
        String delimiter = "";
        for (E element : this) {
            out.append(delimiter).append(element);
            delimiter = ", ";
        }
        return out.append("]").toString();
    }

    @Override
    public boolean add(E e) {
        add(size, e);
        return true;
    }

    @Override
    public E remove(int index) {
        checkIndex(index, size - 1);
        E removed = items[index];
        for (int i = index + 1; i < size; i++) {
            items[i - 1] = items[i];
        }
        items[--size] = null;
        return removed;
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public void add(int index, E element) {
        checkIndex(index, size);
        ensureCapacity(size + 1);
        for (int i = size; i > index; i--) {
            items[i] = items[i - 1];
        }
        items[index] = element;
        size++;
    }

    @Override
    public boolean remove(Object o) {
        int index = indexOf(o);
        if (index < 0) {
            return false;
        }
        remove(index);
        return true;
    }

    @Override
    public E set(int index, E element) {
        checkIndex(index, size - 1);
        E previous = items[index];
        items[index] = element;
        return previous;
    }

    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    @Override
    public void clear() {
        while (size > 0) {
            items[--size] = null;
        }
    }

    @Override
    public int indexOf(Object o) {
        for (int i = 0; i < size; i++) {
            if (same(items[i], o)) {
                return i;
            }
        }
        return -1;
    }

    @Override
    public E get(int index) {
        checkIndex(index, size - 1);
        return items[index];
    }

    @Override
    public boolean contains(Object o) {
        return indexOf(o) >= 0;
    }

    @Override
    public int lastIndexOf(Object o) {
        for (int i = size - 1; i >= 0; i--) {
            if (same(items[i], o)) {
                return i;
            }
        }
        return -1;
    }

    @Override
    public boolean containsAll(Collection<?> c) {
        for (Object element : c) {
            if (!contains(element)) {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean addAll(Collection<? extends E> c) {
        return addAll(size, c);
    }

    //хвост сдвигается один раз сразу на c.size() позиций
    @Override
    public boolean addAll(int index, Collection<? extends E> c) {
        checkIndex(index, size);
        Object[] added = c.toArray();
        ensureCapacity(size + added.length);
        for (int i = size - 1; i >= index; i--) {
            items[i + added.length] = items[i];
        }
        for (int i = 0; i < added.length; i++) {
            items[index + i] = (E) added[i];
        }
        size += added.length;
        return added.length > 0;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        return filter(c, false);
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        return filter(c, true);
    }

    //за один проход оставляет только те элементы, для которых c.contains(...) == keep
    private boolean filter(Collection<?> c, boolean keep) {
        int count = 0;
        for (int i = 0; i < size; i++) {
            if (c.contains(items[i]) == keep) {
                items[count++] = items[i];
            }
        }
        boolean changed = count < size;
        while (size > count) {
            items[--size] = null;
        }
        return changed;
    }

    /////////////////////////////////////////////////////////////////////////
    //////  Дополнительные методы, полезные при отладке
    /////////////////////////////////////////////////////////////////////////

    @Override
    public Iterator<E> iterator() {
        return new Iterator<>() {
            private int index = 0;

            @Override
            public boolean hasNext() {
                return index < size;
            }

            @Override
            public E next() {
                if (!hasNext()) {
                    throw new NoSuchElementException();
                }
                return items[index++];
            }
        };
    }

    @Override
    public Object[] toArray() {
        Object[] array = new Object[size];
        int i = 0;
        for (E element : this) {
            array[i++] = element;
        }
        return array;
    }

    //при нехватке места массив увеличивается в полтора раза,
    //поэтому добавление в конец в среднем стоит O(1)
    @SuppressWarnings("unchecked")
    private void ensureCapacity(int required) {
        if (required <= items.length) {
            return;
        }
        E[] bigger = (E[]) new Object[Math.max(required, items.length * 3 / 2 + 1)];
        for (int i = 0; i < size; i++) {
            bigger[i] = items[i];
        }
        items = bigger;
    }

    private void checkIndex(int index, int max) {
        if (index < 0 || index > max) {
            throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + size);
        }
    }

    private static boolean same(Object a, Object b) {
        return a == null ? b == null : a.equals(b);
    }

    /////////////////////////////////////////////////////////////////////////
    //////  Методы интерфейса, которые заданием не требуются
    /////////////////////////////////////////////////////////////////////////

    @Override
    public List<E> subList(int fromIndex, int toIndex) {
        throw new UnsupportedOperationException();
    }

    @Override
    public ListIterator<E> listIterator(int index) {
        throw new UnsupportedOperationException();
    }

    @Override
    public ListIterator<E> listIterator() {
        throw new UnsupportedOperationException();
    }

    @Override
    public <T> T[] toArray(T[] a) {
        throw new UnsupportedOperationException();
    }
}
