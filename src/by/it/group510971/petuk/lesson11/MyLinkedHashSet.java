package by.it.group510971.petuk.lesson11;

import java.util.Collection;
import java.util.Iterator;
import java.util.Set;

public class MyLinkedHashSet<E> implements Set<E> {

    private static class Node<E> {
        E value;
        Node<E> bucketNext;
        Node<E> prev;
        Node<E> next;
        Node(E value) { this.value = value; }
    }

    private Node<E>[] table;
    private Node<E> head;
    private Node<E> tail;
    private int size;

    @SuppressWarnings("unchecked")
    public MyLinkedHashSet() {
        table = (Node<E>[]) new Node[16];
        size = 0;
    }

    private int bucket(Object o) {
        int h = (o == null) ? 0 : o.hashCode();
        h ^= (h >>> 16);
        return h & (table.length - 1);
    }

    @SuppressWarnings("unchecked")
    private void rehash() {
        Node<E>[] old = table;
        table = (Node<E>[]) new Node[old.length * 2];
        for (Node<E> headB : old) {
            Node<E> cur = headB;
            while (cur != null) {
                Node<E> nextB = cur.bucketNext;
                int b = bucket(cur.value);
                cur.bucketNext = table[b];
                table[b] = cur;
                cur = nextB;
            }
        }
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("[");
        Node<E> cur = head;
        while (cur != null) {
            sb.append(cur.value);
            if (cur.next != null) sb.append(", ");
            cur = cur.next;
        }
        sb.append("]");
        return sb.toString();
    }

    @Override
    public int size() { return size; }

    @Override
    public boolean isEmpty() { return size == 0; }

    @Override
    public void clear() {
        for (int i = 0; i < table.length; i++) table[i] = null;
        head = tail = null;
        size = 0;
    }

    @Override
    public boolean add(E e) {
        int b = bucket(e);
        Node<E> cur = table[b];
        while (cur != null) {
            if (eq(cur.value, e)) return false;
            cur = cur.bucketNext;
        }
        if (size + 1 > table.length * 3 / 4) {
            rehash();
            b = bucket(e);
        }
        Node<E> node = new Node<>(e);
        node.bucketNext = table[b];
        table[b] = node;

        if (tail == null) {
            head = tail = node;
        } else {
            tail.next = node;
            node.prev = tail;
            tail = node;
        }
        size++;
        return true;
    }

    @Override
    public boolean remove(Object o) {
        int b = bucket(o);
        Node<E> prevB = null;
        Node<E> cur = table[b];
        while (cur != null) {
            if (eq(cur.value, o)) {
                // удаляем из бакета
                if (prevB == null) table[b] = cur.bucketNext;
                else prevB.bucketNext = cur.bucketNext;
                // удаляем из списка порядка
                if (cur.prev != null) cur.prev.next = cur.next;
                else head = cur.next;
                if (cur.next != null) cur.next.prev = cur.prev;
                else tail = cur.prev;
                size--;
                return true;
            }
            prevB = cur;
            cur = cur.bucketNext;
        }
        return false;
    }

    @Override
    public boolean contains(Object o) {
        int b = bucket(o);
        Node<E> cur = table[b];
        while (cur != null) {
            if (eq(cur.value, o)) return true;
            cur = cur.bucketNext;
        }
        return false;
    }

    @Override
    public boolean containsAll(Collection<?> c) {
        for (Object o : c) if (!contains(o)) return false;
        return true;
    }

    @Override
    public boolean addAll(Collection<? extends E> c) {
        boolean changed = false;
        for (E e : c) if (add(e)) changed = true;
        return changed;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        boolean changed = false;
        Node<E> cur = head;
        while (cur != null) {
            Node<E> next = cur.next;
            if (c.contains(cur.value)) {
                remove(cur.value);
                changed = true;
            }
            cur = next;
        }
        return changed;
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        boolean changed = false;
        Node<E> cur = head;
        while (cur != null) {
            Node<E> next = cur.next;
            if (!c.contains(cur.value)) {
                remove(cur.value);
                changed = true;
            }
            cur = next;
        }
        return changed;
    }

    private boolean eq(Object a, Object b) {
        return a == null ? b == null : a.equals(b);
    }

    @Override public Iterator<E> iterator() { return null; }
    @Override public Object[] toArray() { return new Object[0]; }
    @Override public <T> T[] toArray(T[] a) { return null; }
}