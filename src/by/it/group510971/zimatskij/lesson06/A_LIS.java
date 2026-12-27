package by.it.group510971.zimatskij.lesson06;

import java.io.FileNotFoundException;
import java.io.InputStream;

/*
Задача на программирование: наибольшая возрастающая подпоследовательность
см.     https://ru.wikipedia.org/wiki/Задача_поиска_наибольшей_увеличивающейся_подпоследовательности
        https://en.wikipedia.org/wiki/Longest_increasing_subsequence

Дано:
    целое число 1≤n≤1000
    массив A[1…n] натуральных чисел, не превосходящих 2E9.

Необходимо:
    Выведите максимальное 1<=k<=n, для которого гарантированно найдётся
    подпоследовательность индексов i[1]<i[2]<…<i[k] <= длины k,
    где каждый элемент A[i[k]] больше любого предыдущего
    т.е. для всех 1<=j<k, A[i[j]]<A[i[j+1]].

Решить задачу МЕТОДАМИ ДИНАМИЧЕСКОГО ПРОГРАММИРОВАНИЯ

    Sample Input:
    5
    1 3 3 2 6

    Sample Output:
    3
*/

public class A_LIS {

  public static void main(String[] args) throws FileNotFoundException {
    InputStream stream = A_LIS.class.getResourceAsStream("dataA.txt");
    A_LIS instance = new A_LIS();
    int result = instance.getSeqSize(stream);
    System.out.print(result);
  }

  int getSeqSize(InputStream stream) throws FileNotFoundException {
    var in = new java.util.Scanner(stream);
    int n = in.nextInt();
    int[] a = new int[n];
    for (int i = 0; i < n; i++) a[i] = in.nextInt();
    int[] tails = new int[n];
    int size = 0;
    for (int x : a) {
      int pos = java.util.Arrays.binarySearch(tails, 0, size, x);
      if (pos < 0) pos = -1 - pos;
      tails[pos] = x;
      if (pos == size) size++;
    }
    return size;
  }
}
