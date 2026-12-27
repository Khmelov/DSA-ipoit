package by.it.group510971.zimatskij.lesson10;

import java.io.*;
import java.util.*;

@SuppressWarnings("unchecked")
public class MyLinkedList<E> implements Deque<E> {
  public int size() {
    return n;
  }

  public boolean isEmpty() {
    return n == 0;
  }

  public boolean containsAll(Collection<?> c) {
    for (Object x : c) if (!contains(x)) return false;
    return true;
  }

  public boolean addAll(Collection<? extends E> c) {
    boolean changed = false;
    for (Object e : c.toArray()) changed |= add((E) e);
    return changed;
  }

  public boolean removeAll(Collection<?> c) {
    return filter(c, false);
  }

  public boolean retainAll(Collection<?> c) {
    return filter(c, true);
  }

  private boolean filter(Collection<?> c, boolean keep) {
    int old = n;
    for (Object x : toArray()) if (c.contains(x) != keep) remove(x);
    return old != n;
  }

  public String toString() {
    StringBuilder s = new StringBuilder("[");
    boolean first = true;
    for (E e : this) {
      if (!first) s.append(", ");
      s.append(e);
      first = false;
    }
    return s.append(']').toString();
  }

  public Object[] toArray() {
    return toArray(new Object[n]);
  }

  public <T> T[] toArray(T[] a) {
    if (a.length < n)
      a = (T[]) java.lang.reflect.Array.newInstance(a.getClass().getComponentType(), n);
    int i = 0;
    for (E e : this) a[i++] = (T) e;
    if (i < a.length) a[i] = null;
    return a;
  }

  public boolean add(E x) {
    addLast(x);
    return true;
  }

  public boolean offer(E x) {
    return add(x);
  }

  public boolean offerLast(E x) {
    return add(x);
  }

  public boolean offerFirst(E x) {
    addFirst(x);
    return true;
  }

  public void push(E x) {
    addFirst(x);
  }

  public E pop() {
    return removeFirst();
  }

  public E poll() {
    return pollFirst();
  }

  public E remove() {
    return removeFirst();
  }

  public E element() {
    return getFirst();
  }

  public E peek() {
    return peekFirst();
  }

  public boolean remove(Object x) {
    return removeFirstOccurrence(x);
  }

  public boolean contains(Object x) {
    for (E e : this) if (Objects.equals(e, x)) return true;
    return false;
  }

  public void clear() {
    while (n > 0) pollFirst();
  }

  public E getFirst() {
    if (n == 0) throw new NoSuchElementException();
    return peekFirst();
  }

  public E removeFirst() {
    if (n == 0) throw new NoSuchElementException();
    return pollFirst();
  }

  public E getLast() {
    if (n == 0) throw new NoSuchElementException();
    return peekLast();
  }

  public E removeLast() {
    if (n == 0) throw new NoSuchElementException();
    return pollLast();
  }

  private static class Node<E> {
    E x;
    Node<E> prev, next;

    Node(E x) {
      this.x = x;
    }
  }

  private int n;
  private Node<E> head, tail;

  public void addFirst(E x) {
    var p = new Node<>(x);
    p.next = head;
    if (head != null) head.prev = p;
    else tail = p;
    head = p;
    n++;
  }

  public void addLast(E x) {
    var p = new Node<>(x);
    p.prev = tail;
    if (tail != null) tail.next = p;
    else head = p;
    tail = p;
    n++;
  }

  private E unlink(Node<E> p) {
    if (p == null) return null;
    if (p.prev == null) head = p.next;
    else p.prev.next = p.next;
    if (p.next == null) tail = p.prev;
    else p.next.prev = p.prev;
    n--;
    return p.x;
  }

  public E peekFirst() {
    return head == null ? null : head.x;
  }

  public E peekLast() {
    return tail == null ? null : tail.x;
  }

  public E pollFirst() {
    return unlink(head);
  }

  public E pollLast() {
    return unlink(tail);
  }

  public E remove(int i) {
    if (i < 0 || i >= n) throw new IndexOutOfBoundsException();
    var p = head;
    while (i-- > 0) p = p.next;
    return unlink(p);
  }

  public boolean removeFirstOccurrence(Object x) {
    for (var p = head; p != null; p = p.next)
      if (Objects.equals(p.x, x)) {
        unlink(p);
        return true;
      }
    return false;
  }

  public Iterator<E> iterator() {
    return new Iterator<>() {
      Node<E> p = head;

      public boolean hasNext() {
        return p != null;
      }

      public E next() {
        if (p == null) throw new NoSuchElementException();
        E e = p.x;
        p = p.next;
        return e;
      }
    };
  }

  public boolean removeLastOccurrence(Object x) {
    for (var p = tail; p != null; p = p.prev)
      if (Objects.equals(p.x, x)) {
        unlink(p);
        return true;
      }
    return false;
  }

  public Iterator<E> descendingIterator() {
    return new Iterator<>() {
      Node<E> p = tail;

      public boolean hasNext() {
        return p != null;
      }

      public E next() {
        if (p == null) throw new NoSuchElementException();
        E e = p.x;
        p = p.prev;
        return e;
      }
    };
  }
}
