package by.it.group510971.krivoshey.lesson11;

import java.util.Collection;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Set;

//множество на отсортированном массиве: поиск бинарный, вставка и удаление со сдвигом
@SuppressWarnings("unchecked")
public class MyTreeSet<E> implements Set<E> {

    private E[] items = (E[]) new Object[10];   //всегда упорядочен по возрастанию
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
    public int size() {
        return size;
    }

    @Override
    public void clear() {
        while (size > 0) {
            items[--size] = null;
        }
    }

    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    @Override
    public boolean add(E element) {
        int index = find(element);
        if (index >= 0) {
            return false;
        }
        index = -index - 1;         //место, где элемент должен стоять
        if (size == items.length) {
            E[] bigger = (E[]) new Object[size * 2];
            for (int i = 0; i < size; i++) {
                bigger[i] = items[i];
            }
            items = bigger;
        }
        for (int i = size; i > index; i--) {
            items[i] = items[i - 1];
        }
        items[index] = element;
        size++;
        return true;
    }

    @Override
    public boolean remove(Object element) {
        int index = find(element);
        if (index < 0) {
            return false;
        }
        for (int i = index + 1; i < size; i++) {
            items[i - 1] = items[i];
        }
        items[--size] = null;
        return true;
    }

    @Override
    public boolean contains(Object element) {
        return find(element) >= 0;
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
        int before = size;
        for (E element : c) {
            add(element);
        }
        return size > before;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        return filter(c, false);
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        return filter(c, true);
    }

    //за один проход оставляет элементы, для которых c.contains(...) == keep.
    //порядок оставшихся не меняется, поэтому сортировать заново не нужно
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

    //бинарный поиск: индекс элемента или -(место вставки)-1, если его нет
    private int find(Object element) {
        Comparable<Object> key = (Comparable<Object>) element;
        int left = 0;
        int right = size - 1;
        while (left <= right) {
            int middle = (left + right) >>> 1;
            int compare = key.compareTo(items[middle]);
            if (compare == 0) {
                return middle;
            }
            if (compare > 0) {
                left = middle + 1;
            } else {
                right = middle - 1;
            }
        }
        return -left - 1;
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

    /////////////////////////////////////////////////////////////////////////
    //////  Методы интерфейса, которые заданием не требуются
    /////////////////////////////////////////////////////////////////////////

    @Override
    public <T> T[] toArray(T[] a) {
        throw new UnsupportedOperationException();
    }
}
