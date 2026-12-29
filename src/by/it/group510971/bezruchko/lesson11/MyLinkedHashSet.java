package by.it.group510971.bezruchko.lesson11;

import java.util.Collection;
import java.util.Iterator;
import java.util.Set;

public class MyLinkedHashSet<E> implements Set<E> {

    private static class Node<E> {
        E value;
        Node<E> next;       // следующее в цепочке бакета (коллизии)
        Node<E> prevOrder;  // предыдущий в порядке добавления
        Node<E> nextOrder;  // следующий в порядке добавления

        Node(E value) {
            this.value = value;
        }
    }

    @SuppressWarnings("unchecked")
    private Node<E>[] buckets = (Node<E>[]) new Node[16];
    private Node<E> headOrder = null;
    private Node<E> tailOrder = null;
    private int size = 0;

    /////////////////////////////////////////////////////////////////////////
    //////               Вспомогательные методы                        ///////
    /////////////////////////////////////////////////////////////////////////

    private int hash(Object o) {
        int h = (o == null) ? 0 : o.hashCode();
        return h ^ (h >>> 16);
    }

    private int bucketIndex(Object o) {
        return hash(o) & (buckets.length - 1);
    }

    private boolean elementsEqual(Object a, Object b) {
        if (a == null) {
            return b == null;
        }
        return a.equals(b);
    }

    private Node<E> findNode(Object o) {
        int idx = bucketIndex(o);
        Node<E> curr = buckets[idx];

        while (curr != null) {
            if (elementsEqual(o, curr.value)) {
                return curr;
            }
            curr = curr.next;
        }

        return null;
    }

    private void unlinkFromOrder(Node<E> node) {
        if (node.prevOrder == null) {
            headOrder = node.nextOrder;
        } else {
            node.prevOrder.nextOrder = node.nextOrder;
        }

        if (node.nextOrder == null) {
            tailOrder = node.prevOrder;
        } else {
            node.nextOrder.prevOrder = node.prevOrder;
        }

        node.prevOrder = null;
        node.nextOrder = null;
    }

    private void unlinkFromBucket(Object o, Node<E> target) {
        int idx = bucketIndex(o);
        Node<E> curr = buckets[idx];
        Node<E> prev = null;

        while (curr != null) {
            if (curr == target) {
                if (prev == null) {
                    buckets[idx] = curr.next;
                } else {
                    prev.next = curr.next;
                }
                curr.next = null;
                return;
            }
            prev = curr;
            curr = curr.next;
        }
    }

    @SuppressWarnings("unchecked")
    private void resize() {
        Node<E>[] old = buckets;
        buckets = (Node<E>[]) new Node[old.length * 2];

        // Обходим элементы в порядке добавления и заново вставляем в бакеты.
        // Порядок в order-списке не меняется.
        Node<E> curr = headOrder;
        while (curr != null) {
            int idx = bucketIndex(curr.value);
            curr.next = buckets[idx];
            buckets[idx] = curr;
            curr = curr.nextOrder;
        }
    }

    /////////////////////////////////////////////////////////////////////////
    //////               Обязательные к реализации методы             ///////
    /////////////////////////////////////////////////////////////////////////

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("[");
        Node<E> curr = headOrder;
        boolean first = true;

        while (curr != null) {
            if (!first) {
                sb.append(", ");
            }
            sb.append(curr.value);
            first = false;
            curr = curr.nextOrder;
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
        for (int i = 0; i < buckets.length; i++) {
            buckets[i] = null;
        }
        headOrder = null;
        tailOrder = null;
        size = 0;
    }

    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    @Override
    public boolean add(E e) {
        if (findNode(e) != null) {
            return false;
        }

        if (size + 1 > buckets.length * 3 / 4) {
            resize();
        }

        Node<E> node = new Node<>(e);

        // вставка в голову бакета
        int idx = bucketIndex(e);
        node.next = buckets[idx];
        buckets[idx] = node;

        // вставка в хвост списка порядка добавления
        if (tailOrder == null) {
            headOrder = node;
            tailOrder = node;
        } else {
            node.prevOrder = tailOrder;
            tailOrder.nextOrder = node;
            tailOrder = node;
        }

        size++;
        return true;
    }

    @Override
    public boolean remove(Object o) {
        Node<E> node = findNode(o);
        if (node == null) {
            return false;
        }

        unlinkFromBucket(o, node);
        unlinkFromOrder(node);
        size--;
        return true;
    }

    @Override
    public boolean contains(Object o) {
        return findNode(o) != null;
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
        Node<E> curr = headOrder;

        while (curr != null) {
            Node<E> next = curr.nextOrder;
            if (!c.contains(curr.value)) {
                unlinkFromBucket(curr.value, curr);
                unlinkFromOrder(curr);
                size--;
                modified = true;
            }
            curr = next;
        }

        return modified;
    }

    /////////////////////////////////////////////////////////////////////////
    //////               Остальные методы интерфейса                   ///////
    /////////////////////////////////////////////////////////////////////////

    @Override
    public Iterator<E> iterator() {
        return new Iterator<E>() {
            private Node<E> current = headOrder;

            @Override
            public boolean hasNext() {
                return current != null;
            }

            @Override
            public E next() {
                E value = current.value;
                current = current.nextOrder;
                return value;
            }
        };
    }

    @Override
    public Object[] toArray() {
        Object[] result = new Object[size];
        int i = 0;
        Node<E> curr = headOrder;
        while (curr != null) {
            result[i++] = curr.value;
            curr = curr.nextOrder;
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
            Node<E> curr = headOrder;
            while (curr != null) {
                result[i++] = (T) curr.value;
                curr = curr.nextOrder;
            }
            return result;
        }

        int i = 0;
        Node<E> curr = headOrder;
        while (curr != null) {
            a[i++] = (T) curr.value;
            curr = curr.nextOrder;
        }
        if (a.length > size) {
            a[size] = null;
        }
        return a;
    }

}