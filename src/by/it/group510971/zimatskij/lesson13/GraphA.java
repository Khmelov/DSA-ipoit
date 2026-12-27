package by.it.group510971.zimatskij.lesson13;

import java.io.*;
import java.util.*;

public class GraphA {
  final Map<String, Set<String>> edges = new TreeMap<>();

  void add(String a, String b) {
    edges.computeIfAbsent(a, x -> new TreeSet<>()).add(b);
    edges.computeIfAbsent(b, x -> new TreeSet<>());
  }

  static GraphA read() {
    GraphA g = new GraphA();
    Scanner in = new Scanner(System.in);
    if (in.hasNextLine())
      for (String edge : in.nextLine().split(",")) {
        String[] v = edge.split("->");
        if (v.length == 2) g.add(v[0].trim(), v[1].trim());
      }
    return g;
  }

  List<String> order() {
    Map<String, Integer> degree = new HashMap<>();
    for (String v : edges.keySet()) degree.put(v, 0);
    for (var row : edges.values()) for (String v : row) degree.merge(v, 1, Integer::sum);
    var ready = new PriorityQueue<String>();
    degree.forEach(
        (v, d) -> {
          if (d == 0) ready.add(v);
        });
    var result = new ArrayList<String>();
    while (!ready.isEmpty()) {
      String v = ready.remove();
      result.add(v);
      for (String w : edges.get(v)) if (degree.merge(w, -1, Integer::sum) == 0) ready.add(w);
    }
    return result;
  }

  public static void main(String[] args) {
    System.out.println(String.join(" ", read().order()));
  }
}
