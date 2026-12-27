package by.it.group510971.zimatskij.lesson14;

import java.io.*;
import java.util.*;

final class Dsu {
  // В корне хранится размер со знаком минус, в остальных ячейках — родитель.
  private final int[] parent;

  Dsu(int count) {
    parent = new int[count];
    Arrays.fill(parent, -1);
  }

  int find(int i) {
    if (parent[i] < 0) return i;
    return parent[i] = find(parent[i]);
  }

  void join(int i, int j) {
    i = find(i);
    j = find(j);
    if (i == j) return;
    if (parent[i] > parent[j]) {
      int t = i;
      i = j;
      j = t;
    }
    parent[i] += parent[j];
    parent[j] = i;
  }

  void print(boolean asc) {
    int[] sizes = new int[parent.length];
    int n = 0;
    for (int x : parent) if (x < 0) sizes[n++] = -x;
    Arrays.sort(sizes, 0, n);
    StringBuilder out = new StringBuilder();
    for (int i = 0; i < n; i++) {
      if (i > 0) out.append(' ');
      out.append(sizes[asc ? i : n - 1 - i]);
    }
    System.out.println(out);
  }
}
