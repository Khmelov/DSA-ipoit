package by.it.group510971.stryhelski.lesson10;

import java.util.*;

public class MyLinkedList<E> implements DequeOps<E> {
    public String toString() {
        return display();
    }

    public Iterator<E> iterator() {
        return iterate(false);
    }

    public Iterator<E> descendingIterator() {
        return iterate(true);
    }

    private class Node {
        E value;
        Node prev, next;

        Node(E x) {
            value = x;
        }
    }

    private Node first, last;
    private int size;

    public int size() {
        return size;
    }

    public void addFirst(E x) {
        Node node = new Node(x);
        node.next = first;
        if (first == null) last = node;
        else first.prev = node;
        first = node;
        size++;
    }

    public void addLast(E x) {
        Node node = new Node(x);
        node.prev = last;
        if (last == null) first = node;
        else last.next = node;
        last = node;
        size++;
    }

    private E unlink(Node node) {
        if (node.prev == null) first = node.next;
        else node.prev.next = node.next;
        if (node.next == null) last = node.prev;
        else node.next.prev = node.prev;
        size--;
        return node.value;
    }

    public E remove(int i) {
        Objects.checkIndex(i, size);
        Node node = first;
        while (i-- > 0) node = node.next;
        return unlink(node);
    }

    public E peekFirst() {
        return first == null ? null : first.value;
    }

    public E peekLast() {
        return last == null ? null : last.value;
    }

    public E pollFirst() {
        return first == null ? null : unlink(first);
    }

    public E pollLast() {
        return last == null ? null : unlink(last);
    }

    private Iterator<E> iterate(boolean reverse) {
        return new Iterator<>() {
            Node current = reverse ? last : first, previous;

            public boolean hasNext() {
                return current != null;
            }

            public E next() {
                if (!hasNext()) throw new NoSuchElementException();
                previous = current;
                current = reverse ? current.prev : current.next;
                return previous.value;
            }

            public void remove() {
                if (previous == null) throw new IllegalStateException();
                unlink(previous);
                previous = null;
            }
        };
    }
}
