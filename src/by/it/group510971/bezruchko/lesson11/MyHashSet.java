package by.it.group510971.bezruchko.lesson11;

import java.util.Collection;
import java.util.Iterator;
import java.util.Set;

public class MyHashSet<E> implements Set<E> {

    private static class Node<E> {
        E value;
        Node<E> next;

        Node(E value, Node<E> next) {
            this.value = value;
            this.next = next;
        }
    }

    @SuppressWarnings("unchecked")
    private Node<E>[] buckets = (Node<E>[]) new Node[16];
    private int size = 0;

    /////////////////////////////////////////////////////////////////////////
    //////               Вспомогательные методы                        ///////
    /////////////////////////////////////////////////////////////////////////

    private int hash(Object o) {
        int h = (o == null) ? 0 : o.hashCode();
        // перемешивание, как в HashMap — распределяет по битам
        return h ^ (h >>> 16);
    }

    private int bucketIndex(Object o) {
        // buckets.length — степень двойки, поэтому можно использовать маску
        return hash(o) & (buckets.length - 1);
    }

    private boolean elementsEqual(Object a, Object b) {
        if (a == null) {
            return b == null;
        }
        return a.equals(b);
    }

    @SuppressWarnings("unchecked")
    private void resize() {
        Node<E>[] old = buckets;
        buckets = (Node<E>[]) new Node[old.length * 2];
        int newSize = 0;

        for (Node<E> head : old) {
            Node<E> curr = head;
            while (curr != null) {
                Node<E> next = curr.next;
                curr.next = null;
                int idx = bucketIndex(curr.value);
                curr.next = buckets[idx];
                buckets[idx] = curr;
                newSize++;
                curr = next;
            }
        }

        size = newSize;
    }

    /////////////////////////////////////////////////////////////////////////
    //////               Обязательные к реализации методы             ///////
    /////////////////////////////////////////////////////////////////////////

    @Override
    public int size() {
        return size;
    }

    @Override
    public void clear() {
        for (int i = 0; i < buckets.length; i++) {
            buckets[i] = null;
        }
        size = 0;
    }

    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    @Override
    public boolean add(E e) {
        if (contains(e)) {
            return false;
        }

        // коэффициент заполнения 0.75
        if (size + 1 > buckets.length * 3 / 4) {
            resize();
        }

        int idx = bucketIndex(e);
        buckets[idx] = new Node<>(e, buckets[idx]);
        size++;
        return true;
    }

    @Override
    public boolean remove(Object o) {
        int idx = bucketIndex(o);
        Node<E> curr = buckets[idx];
        Node<E> prev = null;

        while (curr != null) {
            if (elementsEqual(o, curr.value)) {
                if (prev == null) {
                    buckets[idx] = curr.next;
                } else {
                    prev.next = curr.next;
                }
                size--;
                return true;
            }
            prev = curr;
            curr = curr.next;
        }

        return false;
    }

    @Override
    public boolean contains(Object o) {
        int idx = bucketIndex(o);
        Node<E> curr = buckets[idx];

        while (curr != null) {
            if (elementsEqual(o, curr.value)) {
                return true;
            }
            curr = curr.next;
        }

        return false;
    }

    /////////////////////////////////////////////////////////////////////////
    //////               Методы интерфейса Collection / Set           ///////
    /////////////////////////////////////////////////////////////////////////

    @Override
    public Iterator<E> iterator() {
        return new Iterator<E>() {
            private int currentBucket = 0;
            private Node<E> currentNode = null;

            private void advance() {
                while (currentNode == null && currentBucket < buckets.length) {
                    currentNode = buckets[currentBucket];
                    currentBucket++;
                }
            }

            @Override
            public boolean hasNext() {
                advance();
                return currentNode != null;
            }

            @Override
            public E next() {
                advance();
                E value = currentNode.value;
                currentNode = currentNode.next;
                return value;
            }
        };
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("[");
        boolean first = true;

        for (Node<E> head : buckets) {
            Node<E> curr = head;
            while (curr != null) {
                if (!first) {
                    sb.append(", ");
                }
                sb.append(curr.value);
                first = false;
                curr = curr.next;
            }
        }

        sb.append("]");
        return sb.toString();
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
        for (Object o : c) {
            if (remove(o)) {
                modified = true;
            }
        }
        return modified;
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        boolean modified = false;

        for (int i = 0; i < buckets.length; i++) {
            Node<E> curr = buckets[i];
            Node<E> prev = null;

            while (curr != null) {
                Node<E> next = curr.next;
                if (!c.contains(curr.value)) {
                    if (prev == null) {
                        buckets[i] = next;
                    } else {
                        prev.next = next;
                    }
                    size--;
                    modified = true;
                } else {
                    prev = curr;
                }
                curr = next;
            }
        }

        return modified;
    }

    @Override
    public Object[] toArray() {
        Object[] result = new Object[size];
        int i = 0;

        for (Node<E> head : buckets) {
            Node<E> curr = head;
            while (curr != null) {
                result[i++] = curr.value;
                curr = curr.next;
            }
        }

        return result;
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T[] toArray(T[] a) {
        if (a.length < size) {
            T[] result = (T[]) java.lang.reflect.Array.newInstance(
                    a.getClass().getComponentType(), size);

            int i = 0;
            for (Node<E> head : buckets) {
                Node<E> curr = head;
                while (curr != null) {
                    result[i++] = (T) curr.value;
                    curr = curr.next;
                }
            }
            return result;
        }

        int i = 0;
        for (Node<E> head : buckets) {
            Node<E> curr = head;
            while (curr != null) {
                a[i++] = (T) curr.value;
                curr = curr.next;
            }
        }
        if (a.length > size) {
            a[size] = null;
        }

        return a;
    }

}