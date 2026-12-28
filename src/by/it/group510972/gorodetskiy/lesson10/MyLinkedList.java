package by.it.group510972.gorodetskiy.lesson10;

import java.util.ConcurrentModificationException;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Objects;

public class MyLinkedList<E> implements DequeOperations<E> {
    private static final class Node<E> {
        final E value;
        Node<E> previous, next;
        Node(E value) { this.value = value; }
    }

    private Node<E> first, last;
    private int size, version;

    public int size() { return size; }
    public String toString() { return contents(); }

    private void link(E value, Node<E> previous, Node<E> next) {
        Node<E> node = new Node<>(value);
        node.previous = previous;
        node.next = next;
        if (previous == null) first = node; else previous.next = node;
        if (next == null) last = node; else next.previous = node;
        size++;
        version++;
    }

    private E unlink(Node<E> node) {
        if (node.previous == null) first = node.next; else node.previous.next = node.next;
        if (node.next == null) last = node.previous; else node.next.previous = node.previous;
        size--;
        version++;
        return node.value;
    }

    public void addFirst(E value) { link(value, null, first); }
    public void addLast(E value) { link(value, last, null); }
    public E peekFirst() { return first == null ? null : first.value; }
    public E peekLast() { return last == null ? null : last.value; }
    public E pollFirst() { return first == null ? null : unlink(first); }
    public E pollLast() { return last == null ? null : unlink(last); }
    public E getFirst() { if (first == null) throw new NoSuchElementException(); return first.value; }
    public E getLast() { if (last == null) throw new NoSuchElementException(); return last.value; }
    public E removeFirst() { if (first == null) throw new NoSuchElementException(); return unlink(first); }
    public E removeLast() { if (last == null) throw new NoSuchElementException(); return unlink(last); }

    public E remove(int index) {
        Objects.checkIndex(index, size);
        Node<E> node;
        if (index < size / 2) {
            node = first;
            for (int i = 0; i < index; i++) node = node.next;
        } else {
            node = last;
            for (int i = size - 1; i > index; i--) node = node.previous;
        }
        return unlink(node);
    }

    public void clear() {
        first = last = null;
        size = 0;
        version++;
    }

    public Iterator<E> iterator() { return iterator(false); }
    public Iterator<E> descendingIterator() { return iterator(true); }

    private Iterator<E> iterator(boolean reverse) {
        return new Iterator<>() {
            Node<E> cursor = reverse ? last : first, returned;
            int expected = version;
            public boolean hasNext() { return cursor != null; }
            public E next() {
                if (expected != version) throw new ConcurrentModificationException();
                if (cursor == null) throw new NoSuchElementException();
                returned = cursor;
                cursor = reverse ? cursor.previous : cursor.next;
                return returned.value;
            }
            public void remove() {
                if (expected != version) throw new ConcurrentModificationException();
                if (returned == null) throw new IllegalStateException();
                unlink(returned);
                returned = null;
                expected = version;
            }
        };
    }
}
