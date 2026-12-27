package by.it.group510971.zimatskij.lesson15;

import java.io.*;
import java.util.*;

public class SourceScannerC {
  // При расстоянии меньше 10 оптимальный путь не покидает полосу шириной 9 по обе стороны
  // диагонали.
  static boolean similar(String a, String b) {
    int n = a.length(), m = b.length();
    if (Math.abs(n - m) >= 10) return false;
    if (a.equals(b)) return true;
    int[] prev = new int[m + 1], row = new int[m + 1];
    for (int j = 0; j <= m; j++) prev[j] = j;
    for (int i = 1; i <= n; i++) {
      int left = Math.max(1, i - 9), right = Math.min(m, i + 9);
      row[0] = i;
      if (left > 1) row[left - 1] = 10;
      if (right < m) row[right + 1] = 10;
      int best = i;
      for (int j = left; j <= right; j++) {
        row[j] =
            Math.min(
                1 + Math.min(prev[j], row[j - 1]),
                prev[j - 1] + (a.charAt(i - 1) == b.charAt(j - 1) ? 0 : 1));
        best = Math.min(best, row[j]);
      }
      if (best >= 10) return false;
      int[] t = prev;
      prev = row;
      row = t;
    }
    return prev[m] < 10;
  }

  public static void main(String[] args) throws IOException {
    var files = new ArrayList<>(SourceScannerA.read(2).entrySet());
    files.sort(Comparator.comparingInt(e -> e.getValue().length()));
    Map<String, Set<String>> copies = new TreeMap<>();
    for (int i = 0; i < files.size(); i++) {
      var a = files.get(i);
      for (int j = i + 1; j < files.size(); j++) {
        var b = files.get(j);
        if (b.getValue().length() - a.getValue().length() >= 10) break;
        if (similar(a.getValue(), b.getValue())) {
          copies.computeIfAbsent(a.getKey(), k -> new TreeSet<>()).add(b.getKey());
          copies.computeIfAbsent(b.getKey(), k -> new TreeSet<>()).add(a.getKey());
        }
      }
    }
    copies.forEach(
        (p, others) -> {
          System.out.println(p);
          others.forEach(System.out::println);
          System.out.println();
        });
  }
}
