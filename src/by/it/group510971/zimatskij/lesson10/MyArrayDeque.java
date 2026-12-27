package by.it.group510971.zimatskij.lesson10;

import java.io.*;
import java.util.*;

@SuppressWarnings("unchecked")
public class MyArrayDeque<E> implements Deque<E> {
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

  private E[] a = (E[]) new Object[8];
  private int head, n;

  private int pos(int i) {
    return (head + i) & (a.length - 1);
  }

  private void grow() {
    if (n == a.length) {
      E[] b = (E[]) new Object[n * 2];
      for (int i = 0; i < n; i++) b[i] = a[pos(i)];
      head = 0;
      a = b;
    }
  }

  public void addFirst(E x) {
    grow();
    head = pos(-1);
    a[head] = x;
    n++;
  }

  public void addLast(E x) {
    grow();
    a[pos(n++)] = x;
  }

  public E peekFirst() {
    return n == 0 ? null : a[head];
  }

  public E peekLast() {
    return n == 0 ? null : a[pos(n - 1)];
  }

  public E pollFirst() {
    if (n == 0) return null;
    E x = a[head];
    a[head] = null;
    head = pos(1);
    n--;
    return x;
  }

  public E pollLast() {
    if (n == 0) return null;
    int k = pos(--n);
    E x = a[k];
    a[k] = null;
    return x;
  }

  private boolean erase(Object x, boolean reverse) {
    for (int i = 0; i < n; i++) {
      int j = reverse ? n - 1 - i : i;
      if (Objects.equals(x, a[pos(j)])) {
        for (; j < n - 1; j++) a[pos(j)] = a[pos(j + 1)];
        pollLast();
        return true;
      }
    }
    return false;
  }

  public boolean removeFirstOccurrence(Object x) {
    return erase(x, false);
  }

  public boolean removeLastOccurrence(Object x) {
    return erase(x, true);
  }

  public Iterator<E> iterator() {
    return new Iterator<>() {
      int i;

      public boolean hasNext() {
        return i < n;
      }

      public E next() {
        if (!hasNext()) throw new NoSuchElementException();
        return a[pos(i++)];
      }
    };
  }

  public Iterator<E> descendingIterator() {
    return new Iterator<>() {
      int i;

      public boolean hasNext() {
        return i < n;
      }

      public E next() {
        if (!hasNext()) throw new NoSuchElementException();
        return a[pos(n - 1 - i++)];
      }
    };
  }
}
