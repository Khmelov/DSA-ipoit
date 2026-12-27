package by.it.group510971.zimatskij.lesson14;

import java.io.*;
import java.util.*;

public class StatesHanoiTowerC {
  private final int[] height, first;
  private final Dsu sets;
  private int step;

  private StatesHanoiTowerC(int n) {
    height = new int[] {n, 0, 0};
    first = new int[n + 1];
    Arrays.fill(first, -1);
    sets = new Dsu((1 << n) - 1);
  }

  private void move(int n, int a, int b, int c) {
    if (n == 0) return;
    move(n - 1, a, c, b);
    height[a]--;
    height[b]++;
    int h = Math.max(height[0], Math.max(height[1], height[2]));
    if (first[h] < 0) first[h] = step;
    else sets.join(first[h], step);
    step++;
    move(n - 1, c, b, a);
  }

  public static void main(String[] args) {
    int n = new Scanner(System.in).nextInt();
    var tower = new StatesHanoiTowerC(n);
    tower.move(n, 0, 1, 2);
    tower.sets.print(true);
  }
}
