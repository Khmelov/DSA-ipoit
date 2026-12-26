package by.it.group510971.bezruchko.lesson11;

import java.util.Collection;
import java.util.Iterator;
import java.util.Set;

public class MyTreeSet<E> implements Set<E> {

    // Массив, в котором элементы хранятся в отсортированном порядке
    private Object[] data = new Object[10];
    private int size = 0;

    /////////////////////////////////////////////////////////////////////////
    //////               Вспомогательные методы                        ///////
    /////////////////////////////////////////////////////////////////////////

    @SuppressWarnings("unchecked")
    private int compare(Object a, Object b) {
        return ((Comparable<Object>) a).compareTo(b);
    }

    // Возвращает индекс элемента, если найден,
    // иначе -(точка вставки + 1) — как в Arrays.binarySearch
    private int binarySearch(Object o) {
        int lo = 0;
        int hi = size - 1;

        while (lo <= hi) {
            int mid = (lo + hi) >>> 1;
            int cmp = compare(data[mid], o);

            if (cmp < 0) {
                lo = mid + 1;
            } else if (cmp > 0) {
                hi = mid - 1;
            } else {
                return mid;
            }
        }

        return -(lo + 1);
    }

    private void ensureCapacity(int minCapacity) {
        if (minCapacity > data.length) {
            int newCapacity = data.length * 2;
            if (newCapacity < minCapacity) {
                newCapacity = minCapacity;
            }

            Object[] newData = new Object[newCapacity];
            for (int i = 0; i < size; i++) {
                newData[i] = data[i];
            }
            data = newData;
        }
    }

    /////////////////////////////////////////////////////////////////////////
    //////               Обязательные к реализации методы             ///////
    /////////////////////////////////////////////////////////////////////////

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < size; i++) {
            if (i > 0) {
                sb.append(", ");
            }
            sb.append(data[i]);
        }
        sb.append("]");
        return sb.toString();
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public void clear() {
        for (int i = 0; i < size; i++) {
            data[i] = null;
        }
        size = 0;
    }

    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    @Override
    public boolean add(E e) {
        if (e == null) {
            throw new NullPointerException();
        }

        int pos = binarySearch(e);
        if (pos >= 0) {
            return false; // уже есть
        }

        int insertIndex = -(pos + 1);
        ensureCapacity(size + 1);

        for (int i = size; i > insertIndex; i--) {
            data[i] = data[i - 1];
        }

        data[insertIndex] = e;
        size++;
        return true;
    }

    @Override
    public boolean remove(Object o) {
        int pos = binarySearch(o);
        if (pos < 0) {
            return false;
        }

        for (int i = pos; i < size - 1; i++) {
            data[i] = data[i + 1];
        }

        data[--size] = null;
        return true;
    }

    @Override
    public boolean contains(Object o) {
        return binarySearch(o) >= 0;
    }

    @Override
    public boolean containsAll(Collection<?> c) {
        for (Object o : c) {
            if (!contains(o)) {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean addAll(Collection<? extends E> c) {
        boolean modified = false;
        for (E e : c) {
            if (add(e)) {
                modified = true;
            }
        }
        return modified;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        boolean modified = false;
        int write = 0;

        for (int i = 0; i < size; i++) {
            if (!c.contains(data[i])) {
                data[write++] = data[i];
            } else {
                modified = true;
            }
        }

        for (int i = write; i < size; i++) {
            data[i] = null;
        }
        size = write;

        return modified;
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        boolean modified = false;
        int write = 0;

        for (int i = 0; i < size; i++) {
            if (c.contains(data[i])) {
                data[write++] = data[i];
            } else {
                modified = true;
            }
        }

        for (int i = write; i < size; i++) {
            data[i] = null;
        }
        size = write;

        return modified;
    }

    /////////////////////////////////////////////////////////////////////////
    //////               Остальные методы интерфейса                   ///////
    /////////////////////////////////////////////////////////////////////////

    @Override
    public Iterator<E> iterator() {
        return new Iterator<E>() {
            private int index = 0;

            @Override
            public boolean hasNext() {
                return index < size;
            }

            @Override
            @SuppressWarnings("unchecked")
            public E next() {
                return (E) data[index++];
            }
        };
    }

    @Override
    public Object[] toArray() {
        Object[] result = new Object[size];
        for (int i = 0; i < size; i++) {
            result[i] = data[i];
        }
        return result;
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T[] toArray(T[] a) {
        if (a.length < size) {
            T[] result = (T[]) java.lang.reflect.Array.newInstance(
                    a.getClass().getComponentType(), size);
            for (int i = 0; i < size; i++) {
                result[i] = (T) data[i];
            }
            return result;
        }

        for (int i = 0; i < size; i++) {
            a[i] = (T) data[i];
        }

        if (a.length > size) {
            a[size] = null;
        }

        return a;
    }

}