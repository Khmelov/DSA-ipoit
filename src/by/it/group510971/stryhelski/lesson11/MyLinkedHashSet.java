package by.it.group510971.stryhelski.lesson11;

import java.util.*;

public class MyLinkedHashSet<E> implements SetOps<E> {
    public String toString() {
        return display();
    }

    private static class Node<E> {
        final E value;
        Node<E> next;
        Node<E> before, after;

        Node(E x, Node<E> next) {
            value = x;
            this.next = next;
        }
    }

    @SuppressWarnings("unchecked")
    private Node<E>[] table = new Node[16];

    private int size;

    public int size() {
        return size;
    }

    private int bucket(Object x) {
        int hash = Objects.hashCode(x);
        return (hash ^ (hash >>> 16)) & (table.length - 1);
    }

    public boolean contains(Object x) {
        for (Node<E> n = table[bucket(x)]; n != null; n = n.next)
            if (Objects.equals(n.value, x)) return true;
        return false;
    }

    @SuppressWarnings("unchecked")
    private void grow() {
        Node<E>[] old = table;
        table = new Node[old.length * 2];
        for (Node<E> head : old)
            while (head != null) {
                Node<E> next = head.next;
                int i = bucket(head.value);
                head.next = table[i];
                table[i] = head;
                head = next;
            }
    }

    public boolean add(E x) {
        if (contains(x)) return false;
        if (size == table.length * 3 / 4) grow();
        int i = bucket(x);
        Node<E> n = new Node<>(x, table[i]);
        table[i] = n;
        n.before = last;
        if (last == null) first = n;
        else last.after = n;
        last = n;
        size++;
        return true;
    }

    public boolean remove(Object x) {
        int i = bucket(x);
        Node<E> prev = null;
        for (Node<E> n = table[i]; n != null; n = n.next) {
            if (Objects.equals(n.value, x)) {
                if (prev == null) table[i] = n.next;
                else prev.next = n.next;
                if (n.before == null) first = n.after;
                else n.before.after = n.after;
                if (n.after == null) last = n.before;
                else n.after.before = n.before;
                size--;
                return true;
            }
            prev = n;
        }
        return false;
    }

    public void clear() {
        Arrays.fill(table, null);
        size = 0;
        first = last = null;
    }

    private Node<E> first, last;

    public Iterator<E> iterator() {
        return new Iterator<>() {
            Node<E> current = first;

            public boolean hasNext() {
                return current != null;
            }

            public E next() {
                if (current == null) throw new NoSuchElementException();
                E value = current.value;
                current = current.after;
                return value;
            }
        };
    }
}
