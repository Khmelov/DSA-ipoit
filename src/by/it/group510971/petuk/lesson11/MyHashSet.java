package by.it.group510971.petuk.lesson11;

import java.util.Collection;
import java.util.Iterator;
import java.util.Set;

public class MyHashSet<E> implements Set<E> {

    private static class Node<E> {
        E value;
        Node<E> next;
        Node(E value) { this.value = value; }
    }

    private Node<E>[] table;
    private int size;

    @SuppressWarnings("unchecked")
    public MyHashSet() {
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
        for (Node<E> head : old) {
            Node<E> cur = head;
            while (cur != null) {
                Node<E> next = cur.next;
                int b = bucket(cur.value);
                cur.next = table[b];
                table[b] = cur;
                cur = next;
            }
        }
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("[");
        boolean first = true;
        for (Node<E> head : table) {
            Node<E> cur = head;
            while (cur != null) {
                if (!first) sb.append(", ");
                sb.append(cur.value);
                first = false;
                cur = cur.next;
            }
        }
        sb.append("]");
        return sb.toString();
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    @Override
    public void clear() {
        for (int i = 0; i < table.length; i++) table[i] = null;
        size = 0;
    }

    @Override
    public boolean add(E e) {
        int b = bucket(e);
        Node<E> cur = table[b];
        while (cur != null) {
            if (eq(cur.value, e)) return false;
            cur = cur.next;
        }
        if (size + 1 > table.length * 3 / 4) {
            rehash();
            b = bucket(e);
        }
        Node<E> node = new Node<>(e);
        node.next = table[b];
        table[b] = node;
        size++;
        return true;
    }

    @Override
    public boolean remove(Object o) {
        int b = bucket(o);
        Node<E> prev = null;
        Node<E> cur = table[b];
        while (cur != null) {
            if (eq(cur.value, o)) {
                if (prev == null) table[b] = cur.next;
                else prev.next = cur.next;
                size--;
                return true;
            }
            prev = cur;
            cur = cur.next;
        }
        return false;
    }

    @Override
    public boolean contains(Object o) {
        int b = bucket(o);
        Node<E> cur = table[b];
        while (cur != null) {
            if (eq(cur.value, o)) return true;
            cur = cur.next;
        }
        return false;
    }

    private boolean eq(Object a, Object b) {
        return a == null ? b == null : a.equals(b);
    }

    @Override public Iterator<E> iterator() { return null; }
    @Override public Object[] toArray() { return new Object[0]; }
    @Override public <T> T[] toArray(T[] a) { return null; }
    @Override public boolean containsAll(Collection<?> c) { return false; }
    @Override public boolean addAll(Collection<? extends E> c) { return false; }
    @Override public boolean retainAll(Collection<?> c) { return false; }
    @Override public boolean removeAll(Collection<?> c) { return false; }
}