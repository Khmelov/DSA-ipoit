package by.it.group510971.zimatskij.lesson11;

import java.io.*;
import java.util.*;

@SuppressWarnings("unchecked")
public class MyLinkedHashSet<E> implements Set<E> {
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

  private static class Node<E> {
    E x;
    Node<E> chain, prev, next;

    Node(E x) {
      this.x = x;
    }
  }

  private Node<E>[] buckets = new Node[16];
  private Node<E> head, tail;
  private int n;

  private int index(Object x) {
    int h = Objects.hashCode(x);
    return (h ^ (h >>> 16)) & (buckets.length - 1);
  }

  private void link(Node<E> p) {
    int i = index(p.x);
    p.chain = buckets[i];
    buckets[i] = p;
  }

  public boolean contains(Object x) {
    for (var p = buckets[index(x)]; p != null; p = p.chain) if (Objects.equals(x, p.x)) return true;
    return false;
  }

  public boolean add(E x) {
    if (contains(x)) return false;
    if (n * 4 >= 3 * buckets.length) {
      buckets = new Node[buckets.length * 2];
      for (var p = head; p != null; p = p.next) link(p);
    }
    var p = new Node<>(x);
    link(p);
    p.prev = tail;
    if (tail == null) head = p;
    else tail.next = p;
    tail = p;
    n++;
    return true;
  }

  public boolean remove(Object x) {
    int i = index(x);
    Node<E> last = null;
    for (var p = buckets[i]; p != null; p = p.chain) {
      if (Objects.equals(x, p.x)) {
        if (last == null) buckets[i] = p.chain;
        else last.chain = p.chain;
        if (p.prev == null) head = p.next;
        else p.prev.next = p.next;
        if (p.next == null) tail = p.prev;
        else p.next.prev = p.prev;
        n--;
        return true;
      }
      last = p;
    }
    return false;
  }

  public void clear() {
    buckets = new Node[16];
    head = tail = null;
    n = 0;
  }

  public Iterator<E> iterator() {
    return new Iterator<>() {
      Node<E> p = head;

      public boolean hasNext() {
        return p != null;
      }

      public E next() {
        if (p == null) throw new NoSuchElementException();
        E x = p.x;
        p = p.next;
        return x;
      }
    };
  }
}
