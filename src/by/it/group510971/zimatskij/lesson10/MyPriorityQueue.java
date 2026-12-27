package by.it.group510971.zimatskij.lesson10;

import java.io.*;
import java.util.*;

@SuppressWarnings("unchecked")
public class MyPriorityQueue<E> implements Queue<E> {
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
    int k = 0;
    for (int i = 0; i < n; i++) if (c.contains(a[i]) == keep) a[k++] = a[i];
    while (n > k) a[--n] = null;
    for (int i = n / 2 - 1; i >= 0; i--) down(i);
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

  private int n;
  private E[] a = (E[]) new Object[8];

  private void grow() {
    if (n == a.length) {
      E[] b = (E[]) new Object[2 * n];
      System.arraycopy(a, 0, b, 0, n);
      a = b;
    }
  }

  public void clear() {
    while (n > 0) a[--n] = null;
  }

  public boolean contains(Object x) {
    return indexOf(x) >= 0;
  }

  public int indexOf(Object x) {
    for (int i = 0; i < n; i++) if (Objects.equals(x, a[i])) return i;
    return -1;
  }

  public Iterator<E> iterator() {
    return new Iterator<>() {
      int i;

      public boolean hasNext() {
        return i < n;
      }

      public E next() {
        if (!hasNext()) throw new NoSuchElementException();
        return a[i++];
      }
    };
  }

  private boolean less(int i, int j) {
    return ((Comparable<E>) a[i]).compareTo(a[j]) < 0;
  }

  private void swap(int i, int j) {
    E x = a[i];
    a[i] = a[j];
    a[j] = x;
  }

  private void up(int i) {
    while (i > 0 && less(i, (i - 1) / 2)) {
      swap(i, (i - 1) / 2);
      i = (i - 1) / 2;
    }
  }

  private void down(int i) {
    while (2 * i + 1 < n) {
      int j = 2 * i + 1;
      if (j + 1 < n && less(j + 1, j)) j++;
      if (!less(j, i)) break;
      swap(i, j);
      i = j;
    }
  }

  public boolean add(E e) {
    grow();
    a[n] = e;
    up(n++);
    return true;
  }

  public boolean offer(E e) {
    return add(e);
  }

  public E peek() {
    return n == 0 ? null : a[0];
  }

  public E element() {
    if (n == 0) throw new NoSuchElementException();
    return a[0];
  }

  private E erase(int i) {
    E x = a[i];
    a[i] = a[--n];
    a[n] = null;
    if (i < n) {
      down(i);
      up(i);
    }
    return x;
  }

  public E poll() {
    return n == 0 ? null : erase(0);
  }

  public E remove() {
    if (n == 0) throw new NoSuchElementException();
    return erase(0);
  }

  public boolean remove(Object x) {
    int i = indexOf(x);
    if (i < 0) return false;
    erase(i);
    return true;
  }
}
