package by.it.group510971.zimatskij.lesson14;

import java.io.*;
import java.util.*;

public class PointsA {
  public static void main(String[] args) {
    Scanner in = new Scanner(System.in);
    double d = in.nextDouble();
    int n = in.nextInt();
    Dsu sets = new Dsu(n);
    double[][] p = new double[n][3];
    for (int i = 0; i < n; i++) {
      for (int k = 0; k < 3; k++) p[i][k] = in.nextDouble();
      for (int j = 0; j < i; j++) {
        double sum = 0;
        for (int k = 0; k < 3; k++) {
          double delta = p[i][k] - p[j][k];
          sum += delta * delta;
        }
        if (sum < d * d) sets.join(i, j);
      }
    }
    sets.print(false);
  }
}
