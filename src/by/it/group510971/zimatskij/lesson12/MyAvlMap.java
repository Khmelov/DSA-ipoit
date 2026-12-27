package by.it.group510971.zimatskij.lesson12;

import java.io.*;
import java.util.*;

public class MyAvlMap implements Map<Integer, String> {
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
    return null;
  }

  public String remove(Object key) {
    int k = (Integer) key;
    Node p = find(k);
    if (p == null) return null;
    String old = p.v;
    n--;
    root = delete(root, k);
    return old;
  }

  private Node left(Node p) {
    Node q = p.r;
    p.r = q.l;
    q.l = p;
    fix(p);
    fix(q);
    return q;
  }

  private Node right(Node p) {
    Node q = p.l;
    p.l = q.r;
    q.r = p;
    fix(p);
    fix(q);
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

  private int height(Node p) {
    return p == null ? 0 : p.h;
  }

  private void fix(Node p) {
    p.h = 1 + Math.max(height(p.l), height(p.r));
  }

  private Node balance(Node p) {
    fix(p);
    int d = height(p.l) - height(p.r);
    if (d > 1) {
      if (height(p.l.l) < height(p.l.r)) p.l = left(p.l);
      return right(p);
    }
    if (d < -1) {
      if (height(p.r.r) < height(p.r.l)) p.r = right(p.r);
      return left(p);
    }
    return p;
  }

  private Node delete(Node p, int k) {
    if (k < p.k) p.l = delete(p.l, k);
    else if (k > p.k) p.r = delete(p.r, k);
    else {
      if (p.l == null) return p.r;
      if (p.r == null) return p.l;
      Node q = min(p.r);
      p.k = q.k;
      p.v = q.v;
      p.r = delete(p.r, q.k);
    }
    return balance(p);
  }
}
