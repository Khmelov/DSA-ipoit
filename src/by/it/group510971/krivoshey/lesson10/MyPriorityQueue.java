package by.it.group510971.krivoshey.lesson10;

import java.util.Collection;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Queue;

//очередь с приоритетом на двоичной куче: в корне всегда наименьший элемент
@SuppressWarnings("unchecked")
public class MyPriorityQueue<E> implements Queue<E> {

    //у узла i родитель (i-1)/2, а дети 2*i+1 и 2*i+2
    private E[] heap = (E[]) new Object[11];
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
            heap[--size] = null;
        }
    }

    @Override
    public boolean add(E element) {
        return offer(element);
    }

    @Override
    public E remove() {
        checkNotEmpty();
        return poll();
    }

    @Override
    public boolean contains(Object element) {
        return indexOf(element) >= 0;
    }

    @Override
    public boolean offer(E element) {
        if (element == null) {
            throw new NullPointerException();
        }
        if (size == heap.length) {
            E[] bigger = (E[]) new Object[size * 2];
            for (int i = 0; i < size; i++) {
                bigger[i] = heap[i];
            }
            heap = bigger;
        }
        heap[size] = element;
        siftUp(size++);
        return true;
    }

    @Override
    public E poll() {
        if (size == 0) {
            return null;
        }
        E result = heap[0];
        heap[0] = heap[--size];     //последний лист ставим в корень
        heap[size] = null;
        siftDown(0);
        return result;
    }

    @Override
    public E peek() {
        return size == 0 ? null : heap[0];
    }

    @Override
    public E element() {
        checkNotEmpty();
        return heap[0];
    }

    @Override
    public boolean isEmpty() {
        return size == 0;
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
        for (E element : c) {
            offer(element);
        }
        return !c.isEmpty();
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        return filter(c, false);
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        return filter(c, true);
    }

    //за один проход оставляет элементы, для которых c.contains(...) == keep,
    //и затем один раз перестраивает кучу. Вместе это O(n), а не O(n log n)
    private boolean filter(Collection<?> c, boolean keep) {
        int count = 0;
        for (int i = 0; i < size; i++) {
            if (c.contains(heap[i]) == keep) {
                heap[count++] = heap[i];
            }
        }
        if (count == size) {
            return false;
        }
        while (size > count) {
            heap[--size] = null;
        }
        for (int i = size / 2 - 1; i >= 0; i--) {
            siftDown(i);
        }
        return true;
    }

    private void siftUp(int i) {
        E element = heap[i];
        while (i > 0) {
            int parent = (i - 1) / 2;
            if (compare(element, heap[parent]) >= 0) {
                break;
            }
            heap[i] = heap[parent];
            i = parent;
        }
        heap[i] = element;
    }

    private void siftDown(int i) {
        E element = heap[i];
        while (2 * i + 1 < size) {
            int child = 2 * i + 1;
            if (child + 1 < size && compare(heap[child], heap[child + 1]) > 0) {
                child++;            //выбираем меньшего из детей
            }
            if (compare(element, heap[child]) <= 0) {
                break;
            }
            heap[i] = heap[child];
            i = child;
        }
        heap[i] = element;
    }

    private int compare(E a, E b) {
        return ((Comparable<? super E>) a).compareTo(b);
    }

    private int indexOf(Object element) {
        for (int i = 0; i < size; i++) {
            if (heap[i].equals(element)) {
                return i;
            }
        }
        return -1;
    }

    private void checkNotEmpty() {
        if (size == 0) {
            throw new NoSuchElementException();
        }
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
                return heap[index++];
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
    public boolean remove(Object o) {
        throw new UnsupportedOperationException();
    }

    @Override
    public <T> T[] toArray(T[] a) {
        throw new UnsupportedOperationException();
    }
}
