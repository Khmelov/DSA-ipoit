package by.it.group510971.zimatskij.lesson02;

/*
Даны
1) объем рюкзака 4
2) число возможных предметов 60
3) сам набор предметов
    100 50
    120 30
    100 50
Все это указано в файле (by/it/group510971.zimatskij/lesson02/greedyKnapsack.txt)

Необходимо собрать наиболее дорогой вариант рюкзака для этого объема
Предметы можно резать на кусочки (т.е. алгоритм будет жадным)
 */

import java.io.FileNotFoundException;
import java.io.InputStream;
import java.util.Scanner;

public class C_GreedyKnapsack {
  public static void main(String[] args) throws FileNotFoundException {
    long startTime = System.currentTimeMillis();
    InputStream inputStream = C_GreedyKnapsack.class.getResourceAsStream("greedyKnapsack.txt");
    double costFinal = new C_GreedyKnapsack().calc(inputStream);
    long finishTime = System.currentTimeMillis();
    System.out.printf("Общая стоимость %f (время %d)", costFinal, finishTime - startTime);
  }

  double calc(InputStream inputStream) throws FileNotFoundException {
    Scanner in = new Scanner(inputStream);
    int n = in.nextInt(), free = in.nextInt();
    record Cargo(int cost, int weight) {}
    Cargo[] items = new Cargo[n];
    for (int i = 0; i < n; i++) items[i] = new Cargo(in.nextInt(), in.nextInt());
    java.util.Arrays.sort(
        items, (a, b) -> Long.compare((long) b.cost * a.weight, (long) a.cost * b.weight));
    double sum = 0;
    for (Cargo c : items) {
      int take = Math.min(free, c.weight);
      sum += take * (double) c.cost / c.weight;
      free -= take;
    }
    return sum;
  }
}
