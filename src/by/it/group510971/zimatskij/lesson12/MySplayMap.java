package by.it.group510971.zimatskij.lesson12;

import java.io.*;
import java.util.*;

public class MySplayMap implements NavigableMap<Integer, String> {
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
    root = splay(root, k);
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
    return q;
  }

  private Node right(Node p) {
    Node q = p.l;
    p.l = q.r;
    q.r = p;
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

  private Node splay(Node p, int k) {
    if (p == null || p.k == k) return p;
    if (k < p.k) {
      if (p.l == null) return p;
      if (k < p.l.k) {
        p.l.l = splay(p.l.l, k);
        p = right(p);
      } else if (k > p.l.k) {
        p.l.r = splay(p.l.r, k);
        if (p.l.r != null) p.l = left(p.l);
      }
      return p.l == null ? p : right(p);
    }
    if (p.r == null) return p;
    if (k > p.r.k) {
      p.r.r = splay(p.r.r, k);
      p = left(p);
    } else if (k < p.r.k) {
      p.r.l = splay(p.r.l, k);
      if (p.r.l != null) p.r = right(p.r);
    }
    return p.r == null ? p : left(p);
  }

  private Node insert(Node p, int k, String v) {
    Node x = new Node(k, v);
    if (p != null) {
      if (k < p.k) {
        x.l = p.l;
        p.l = null;
        x.r = p;
      } else {
        x.r = p.r;
        p.r = null;
        x.l = p;
      }
    }
    return x;
  }

  private Node delete(Node p, int k) {
    if (p.l == null) return p.r;
    Node q = splay(p.l, k);
    q.r = p.r;
    return q;
  }

  private Integer near(int k, boolean up, boolean equal) {
    Node p = root, best = null;
    while (p != null) {
      if (p.k == k && equal) {
        best = p;
        break;
      }
      if (up ? p.k > k : p.k < k) {
        best = p;
        p = up ? p.l : p.r;
      } else p = up ? p.r : p.l;
    }
    if (best == null) return null;
    root = splay(root, best.k);
    return best.k;
  }

  public Integer floorKey(Integer k) {
    return near(k, false, true);
  }

  public Integer lowerKey(Integer k) {
    return near(k, false, false);
  }

  public Integer higherKey(Integer k) {
    return near(k, true, false);
  }

  public Integer ceilingKey(Integer k) {
    return near(k, true, true);
  }

  public Entry<Integer, String> lowerEntry(Integer k) {
    throw new UnsupportedOperationException();
  }

  public Entry<Integer, String> higherEntry(Integer k) {
    throw new UnsupportedOperationException();
  }

  public Entry<Integer, String> ceilingEntry(Integer k) {
    throw new UnsupportedOperationException();
  }

  public Entry<Integer, String> floorEntry(Integer k) {
    throw new UnsupportedOperationException();
  }

  public Entry<Integer, String> firstEntry() {
    throw new UnsupportedOperationException();
  }

  public Entry<Integer, String> lastEntry() {
    throw new UnsupportedOperationException();
  }

  public Entry<Integer, String> pollFirstEntry() {
    throw new UnsupportedOperationException();
  }

  public Entry<Integer, String> pollLastEntry() {
    throw new UnsupportedOperationException();
  }

  public NavigableSet<Integer> navigableKeySet() {
    throw new UnsupportedOperationException();
  }

  public NavigableSet<Integer> descendingKeySet() {
    throw new UnsupportedOperationException();
  }

  public NavigableMap<Integer, String> descendingMap() {
    throw new UnsupportedOperationException();
  }

  public NavigableMap<Integer, String> headMap(Integer k, boolean b) {
    throw new UnsupportedOperationException();
  }

  public NavigableMap<Integer, String> tailMap(Integer k, boolean b) {
    throw new UnsupportedOperationException();
  }

  public NavigableMap<Integer, String> subMap(Integer a, boolean b, Integer c, boolean d) {
    throw new UnsupportedOperationException();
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

  private MySplayMap range(Integer a, Integer b) {
    MySplayMap out = new MySplayMap();
    copy(root, out, a, b);
    return out;
  }

  private void copy(Node p, MySplayMap out, Integer a, Integer b) {
    if (p == null) return;
    boolean low = a == null || p.k >= a, high = b == null || p.k < b;
    if (low) copy(p.l, out, a, b);
    if (low && high) out.put(p.k, p.v);
    if (high) copy(p.r, out, a, b);
  }
}
