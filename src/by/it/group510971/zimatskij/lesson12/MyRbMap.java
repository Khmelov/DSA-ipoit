package by.it.group510971.zimatskij.lesson12;

import java.io.*;
import java.util.*;

public class MyRbMap implements SortedMap<Integer, String> {
  private static class Node {
    int k, h = 1;
    String v;
    Node l, r;
    boolean red = true;

    Node(int k, String v) {
      this.k = k;
      this.v = v;
    }
  }

  private Node root;
  private int n;

  public int size() {
    return n;
  }

  public boolean isEmpty() {
    return n == 0;
  }

  public void clear() {
    root = null;
    n = 0;
  }

  private Node find(int k) {
    Node p = root;
    while (p != null && p.k != k) p = k < p.k ? p.l : p.r;
    return p;
  }

  public String get(Object key) {
    Node p = find((Integer) key);
    return p == null ? null : p.v;
  }

  public boolean containsKey(Object key) {
    return find((Integer) key) != null;
  }

  public boolean containsValue(Object v) {
    return has(root, v);
  }

  private boolean has(Node p, Object v) {
    return p != null && (Objects.equals(p.v, v) || has(p.l, v) || has(p.r, v));
  }

  public String toString() {
    StringBuilder s = new StringBuilder("{");
    print(root, s);
    return s.append('}').toString();
  }

  private void print(Node p, StringBuilder s) {
    if (p == null) return;
    print(p.l, s);
    if (s.length() > 1) s.append(", ");
    s.append(p.k).append('=').append(p.v);
    print(p.r, s);
  }

  public String put(Integer k, String v) {
    Node p = find(k);
    if (p != null) {
      String old = p.v;
      p.v = v;
      return old;
    }
    n++;
    root = insert(root, k, v);
    root.red = false;
    return null;
  }

  public String remove(Object key) {
    int k = (Integer) key;
    Node p = find(k);
    if (p == null) return null;
    String old = p.v;
    n--;
    if (!red(root.l) && !red(root.r)) root.red = true;
    root = delete(root, k);
    if (root != null) root.red = false;
    return old;
  }

  private Node left(Node p) {
    Node q = p.r;
    p.r = q.l;
    q.l = p;
    q.red = p.red;
    p.red = true;
    return q;
  }

  private Node right(Node p) {
    Node q = p.l;
    p.l = q.r;
    q.r = p;
    q.red = p.red;
    p.red = true;
    return q;
  }

  public void putAll(Map<? extends Integer, ? extends String> m) {
    m.forEach(this::put);
  }

  public Set<Integer> keySet() {
    throw new UnsupportedOperationException();
  }

  public Collection<String> values() {
    throw new UnsupportedOperationException();
  }

  public Set<Entry<Integer, String>> entrySet() {
    throw new UnsupportedOperationException();
  }

  private Node insert(Node p, int k, String v) {
    if (p == null) return new Node(k, v);
    if (k < p.k) p.l = insert(p.l, k, v);
    else p.r = insert(p.r, k, v);
    return balance(p);
  }

  private Node min(Node p) {
    while (p.l != null) p = p.l;
    return p;
  }

  private boolean red(Node p) {
    return p != null && p.red;
  }

  private void flip(Node p) {
    p.red = !p.red;
    p.l.red = !p.l.red;
    p.r.red = !p.r.red;
  }

  private Node balance(Node p) {
    if (red(p.r) && !red(p.l)) p = left(p);
    if (red(p.l) && red(p.l.l)) p = right(p);
    if (red(p.l) && red(p.r)) flip(p);
    return p;
  }

  // Перенос красной связи в поддерево перед спуском.
  private Node moveLeft(Node p) {
    flip(p);
    if (red(p.r.l)) {
      p.r = right(p.r);
      p = left(p);
      flip(p);
    }
    return p;
  }

  private Node moveRight(Node p) {
    flip(p);
    if (red(p.l.l)) {
      p = right(p);
      flip(p);
    }
    return p;
  }

  private Node delete(Node p, int k) {
    if (k < p.k) {
      if (!red(p.l) && !red(p.l.l)) p = moveLeft(p);
      p.l = delete(p.l, k);
    } else {
      if (red(p.l)) p = right(p);
      if (k == p.k && p.r == null) return null;
      if (!red(p.r) && !red(p.r.l)) p = moveRight(p);
      if (k == p.k) {
        Node q = min(p.r);
        p.k = q.k;
        p.v = q.v;
        p.r = delete(p.r, q.k);
      } else p.r = delete(p.r, k);
    }
    return balance(p);
  }

  public Comparator<Integer> comparator() {
    return null;
  }

  public Integer firstKey() {
    Node p = root;
    if (p == null) throw new NoSuchElementException();
    while (p.l != null) p = p.l;
    return p.k;
  }

  public Integer lastKey() {
    Node p = root;
    if (p == null) throw new NoSuchElementException();
    while (p.r != null) p = p.r;
    return p.k;
  }

  public SortedMap<Integer, String> headMap(Integer k) {
    return range(null, k);
  }

  public SortedMap<Integer, String> tailMap(Integer k) {
    return range(k, null);
  }

  public SortedMap<Integer, String> subMap(Integer a, Integer b) {
    return range(a, b);
  }

  private MyRbMap range(Integer a, Integer b) {
    MyRbMap out = new MyRbMap();
    copy(root, out, a, b);
    return out;
  }

  private void copy(Node p, MyRbMap out, Integer a, Integer b) {
    if (p == null) return;
    boolean low = a == null || p.k >= a, high = b == null || p.k < b;
    if (low) copy(p.l, out, a, b);
    if (low && high) out.put(p.k, p.v);
    if (high) copy(p.r, out, a, b);
  }
}
