package by.it.group510971.bruyevich.lesson10;

import java.util.*;

public class MyLinkedList<E> implements Deque<E> {
    private static class Node<T> {
        T item;
        Node<T> prev, next;

        Node(T x) {
            item = x;
        }
    }

    private Node<E> first, last;
    private int size;

    private void linkFirst(E e) {
        if (e == null) throw new NullPointerException();
        Node<E> n = new Node<>(e);
        n.next = first;
        if (first == null) last = n;
        else first.prev = n;
        first = n;
        size++;
    }

    private void linkLast(E e) {
        if (e == null) throw new NullPointerException();
        Node<E> n = new Node<>(e);
        n.prev = last;
        if (last == null) first = n;
        else last.next = n;
        last = n;
        size++;
    }

    private E unlink(Node<E> n) {
        if (n.prev == null) first = n.next;
        else n.prev.next = n.next;
        if (n.next == null) last = n.prev;
        else n.next.prev = n.prev;
        size--;
        return n.item;
    }

    @Override
    public String toString() {
        StringJoiner j = new StringJoiner(", ", "[", "]");
        for (Node<E> n = first; n != null; n = n.next) j.add(String.valueOf(n.item));
        return j.toString();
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
    public void addFirst(E e) {
        linkFirst(e);
    }

    @Override
    public void addLast(E e) {
        linkLast(e);
    }

    @Override
    public boolean add(E e) {
        linkLast(e);
        return true;
    }

    @Override
    public boolean offer(E e) {
        return offerLast(e);
    }

    @Override
    public boolean offerFirst(E e) {
        linkFirst(e);
        return true;
    }

    @Override
    public boolean offerLast(E e) {
        linkLast(e);
        return true;
    }

    @Override
    public E getFirst() {
        if (first == null) throw new NoSuchElementException();
        return first.item;
    }

    @Override
    public E getLast() {
        if (last == null) throw new NoSuchElementException();
        return last.item;
    }

    @Override
    public E element() {
        return getFirst();
    }

    @Override
    public E peek() {
        return peekFirst();
    }

    @Override
    public E peekFirst() {
        return first == null ? null : first.item;
    }

    @Override
    public E peekLast() {
        return last == null ? null : last.item;
    }

    @Override
    public E remove() {
        return removeFirst();
    }

    @Override
    public E removeFirst() {
        if (first == null) throw new NoSuchElementException();
        return unlink(first);
    }

    @Override
    public E removeLast() {
        if (last == null) throw new NoSuchElementException();
        return unlink(last);
    }

    @Override
    public E poll() {
        return pollFirst();
    }

    @Override
    public E pollFirst() {
        return first == null ? null : unlink(first);
    }

    @Override
    public E pollLast() {
        return last == null ? null : unlink(last);
    }

    @Override
    public void push(E e) {
        linkFirst(e);
    }

    @Override
    public E pop() {
        return removeFirst();
    }

    @Override
    public boolean contains(Object o) {
        for (Node<E> n = first; n != null; n = n.next) if (Objects.equals(n.item, o)) return true;
        return false;
    }

    @Override
    public boolean remove(Object o) {
        for (Node<E> n = first; n != null; n = n.next)
            if (Objects.equals(n.item, o)) {
                unlink(n);
                return true;
            }
        return false;
    }

    @Override
    public boolean removeFirstOccurrence(Object o) {
        return remove(o);
    }

    @Override
    public boolean removeLastOccurrence(Object o) {
        for (Node<E> n = last; n != null; n = n.prev)
            if (Objects.equals(n.item, o)) {
                unlink(n);
                return true;
            }
        return false;
    }

    @Override
    public Iterator<E> iterator() {
        return new It(false);
    }

    @Override
    public Iterator<E> descendingIterator() {
        return new It(true);
    }

    private class It implements Iterator<E> {
        Node<E> next, lastRet;
        boolean reverse;

        It(boolean r) {
            reverse = r;
            next = r ? last : first;
        }

        public boolean hasNext() {
            return next != null;
        }

        public E next() {
            if (next == null) throw new NoSuchElementException();
            lastRet = next;
            next = reverse ? next.prev : next.next;
            return lastRet.item;
        }

        public void remove() {
            if (lastRet == null) throw new IllegalStateException();
            unlink(lastRet);
            lastRet = null;
        }
    }

    @Override
    public boolean containsAll(Collection<?> c) {
        for (Object x : c) if (!contains(x)) return false;
        return true;
    }

    @Override
    public boolean addAll(Collection<? extends E> c) {
        boolean changed = false;
        for (E e : c) {
            linkLast(e);
            changed = true;
        }
        return changed;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        boolean changed = false;
        for (Node<E> n = first; n != null; ) {
            Node<E> next = n.next;
            if (c.contains(n.item)) {
                unlink(n);
                changed = true;
            }
            n = next;
        }
        return changed;
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        boolean changed = false;
        for (Node<E> n = first; n != null; ) {
            Node<E> next = n.next;
            if (!c.contains(n.item)) {
                unlink(n);
                changed = true;
            }
            n = next;
        }
        return changed;
    }

    @Override
    public void clear() {
        first = last = null;
        size = 0;
    }

    @Override
    public Object[] toArray() {
        Object[] a = new Object[size];
        int i = 0;
        for (Node<E> n = first; n != null; n = n.next) a[i++] = n.item;
        return a;
    }

    @SuppressWarnings("unchecked")
    @Override
    public <T> T[] toArray(T[] a) {
        if (a.length < size) a = (T[]) java.lang.reflect.Array.newInstance(a.getClass().getComponentType(), size);
        int i = 0;
        for (Node<E> n = first; n != null; n = n.next) a[i++] = (T) n.item;
        if (a.length > size) a[size] = null;
        return a;
    }

    public E remove(int index) {
        if (index < 0 || index >= size) throw new IndexOutOfBoundsException(index);
        Node<E> n = first;
        while (index-- > 0) n = n.next;
        return unlink(n);
    }
}
