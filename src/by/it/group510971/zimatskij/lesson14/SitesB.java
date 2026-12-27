package by.it.group510971.zimatskij.lesson14;

import java.io.*;
import java.util.*;

public class SitesB {
  public static void main(String[] args) {
    Scanner in = new Scanner(System.in);
    Map<String, Integer> ids = new HashMap<>();
    List<int[]> pairs = new ArrayList<>();
    while (in.hasNext()) {
      String s = in.next();
      if (s.equals("end")) break;
      int i = s.indexOf('+');
      pairs.add(
          new int[] {
            ids.computeIfAbsent(s.substring(0, i), x -> ids.size()),
            ids.computeIfAbsent(s.substring(i + 1), x -> ids.size())
          });
    }
    Dsu sets = new Dsu(ids.size());
    for (int[] p : pairs) sets.join(p[0], p[1]);
    sets.print(false);
  }
}
