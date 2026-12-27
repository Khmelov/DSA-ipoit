package by.it.group510971.zimatskij.lesson08;

import java.io.FileNotFoundException;
import java.io.InputStream;

/*
Задача на программирование: рюкзак без повторов

Первая строка входа содержит целые числа
    1<=W<=100000     вместимость рюкзака
    1<=n<=300        число золотых слитков
                    (каждый можно использовать только один раз).
Следующая строка содержит n целых чисел, задающих веса каждого из слитков:
  0<=w[1]<=100000 ,..., 0<=w[n]<=100000

Найдите методами динамического программирования
максимальный вес золота, который можно унести в рюкзаке.

Sample Input:
10 3
1 4 8
Sample Output:
9

*/

public class B_Knapsack {

  int getMaxWeight(InputStream stream) {
    var in = new java.util.Scanner(stream);
    int cap = in.nextInt(), n = in.nextInt();
    int[] dp = new int[cap + 1];
    while (n-- > 0) {
      int w = in.nextInt();
      for (int j = cap; j >= w; j--) dp[j] = Math.max(dp[j], dp[j - w] + w);
    }
    return dp[cap];
  }

  public static void main(String[] args) throws FileNotFoundException {
    InputStream stream = B_Knapsack.class.getResourceAsStream("dataB.txt");
    B_Knapsack instance = new B_Knapsack();
    int res = instance.getMaxWeight(stream);
    System.out.println(res);
  }
}
