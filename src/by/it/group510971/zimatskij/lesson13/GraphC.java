package by.it.group510971.zimatskij.lesson13;

import java.io.*;
import java.util.*;

public class GraphC {
  private static void visit(GraphA g, String v, Set<String> seen, Collection<String> out) {
    if (!seen.add(v)) return;
    for (String w : g.edges.get(v)) visit(g, w, seen, out);
    out.add(v);
  }

  public static void main(String[] args) {
    GraphA g = GraphA.read(), reverse = new GraphA();
    g.edges.forEach((v, row) -> row.forEach(w -> reverse.add(w, v)));
    var seen = new HashSet<String>();
    var finish = new ArrayDeque<String>();
    for (String v : g.edges.keySet()) visit(g, v, seen, finish);
    seen.clear();
    while (!finish.isEmpty()) {
      String v = finish.removeLast();
      if (!seen.contains(v)) {
        var component = new TreeSet<String>();
        visit(reverse, v, seen, component);
        System.out.println(String.join("", component));
      }
    }
  }
}
