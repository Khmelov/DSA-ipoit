package by.it.group510971.zimatskij.lesson11;

import java.io.*;
import java.util.*;

@SuppressWarnings("unchecked")
public class MyTreeSet<E> implements Set<E> {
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

  private int search(Object x) {
    int l = 0, r = n;
    while (l < r) {
      int m = (l + r) >>> 1;
      int cmp = ((Comparable<E>) x).compareTo(a[m]);
      if (cmp == 0) return m;
      if (cmp < 0) r = m;
      else l = m + 1;
    }
    return -l - 1;
  }

  public boolean contains(Object x) {
    return search(x) >= 0;
  }

  public boolean add(E x) {
    int i = search(x);
    if (i >= 0) return false;
    i = -1 - i;
    grow();
    System.arraycopy(a, i, a, i + 1, n - i);
    a[i] = x;
    n++;
    return true;
  }

  public boolean remove(Object x) {
    int i = search(x);
    if (i < 0) return false;
    System.arraycopy(a, i + 1, a, i, n - 1 - i);
    a[--n] = null;
    return true;
  }
}
