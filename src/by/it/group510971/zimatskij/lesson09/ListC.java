package by.it.group510971.zimatskij.lesson09;

import java.io.*;
import java.util.*;

@SuppressWarnings("unchecked")
public class ListC<E> implements List<E> {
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

  private void check(int i) {
    if (i < 0 || i >= n) throw new IndexOutOfBoundsException();
  }

  public E get(int i) {
    check(i);
    return a[i];
  }

  public E set(int i, E e) {
    E old = get(i);
    a[i] = e;
    return old;
  }

  public int lastIndexOf(Object x) {
    for (int i = n - 1; i >= 0; i--) if (Objects.equals(a[i], x)) return i;
    return -1;
  }

  public boolean add(E e) {
    add(n, e);
    return true;
  }

  public void add(int i, E e) {
    if (i < 0 || i > n) throw new IndexOutOfBoundsException();
    grow();
    System.arraycopy(a, i, a, i + 1, n - i);
    a[i] = e;
    n++;
  }

  public E remove(int i) {
    E old = get(i);
    System.arraycopy(a, i + 1, a, i, n - i - 1);
    a[--n] = null;
    return old;
  }

  public boolean remove(Object x) {
    int i = indexOf(x);
    if (i < 0) return false;
    remove(i);
    return true;
  }

  public boolean addAll(int i, Collection<? extends E> c) {
    if (i < 0 || i > n) throw new IndexOutOfBoundsException();
    for (Object e : c.toArray()) add(i++, (E) e);
    return !c.isEmpty();
  }

  public List<E> subList(int i, int j) {
    throw new UnsupportedOperationException();
  }

  public ListIterator<E> listIterator() {
    return listIterator(0);
  }

  public ListIterator<E> listIterator(int start) {
    if (start < 0 || start > n) throw new IndexOutOfBoundsException();
    return new ListIterator<>() {
      int i = start, last = -1;

      public boolean hasNext() {
        return i < n;
      }

      public boolean hasPrevious() {
        return i > 0;
      }

      public int nextIndex() {
        return i;
      }

      public int previousIndex() {
        return i - 1;
      }

      public E next() {
        if (!hasNext()) throw new NoSuchElementException();
        return a[last = i++];
      }

      public E previous() {
        if (!hasPrevious()) throw new NoSuchElementException();
        return a[last = --i];
      }

      public void remove() {
        if (last < 0) throw new IllegalStateException();
        ListC.this.remove(last);
        if (last < i) i--;
        last = -1;
      }

      public void set(E e) {
        if (last < 0) throw new IllegalStateException();
        a[last] = e;
      }

      public void add(E e) {
        ListC.this.add(i++, e);
        last = -1;
      }
    };
  }
}
