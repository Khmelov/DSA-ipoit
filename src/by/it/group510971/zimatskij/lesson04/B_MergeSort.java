package by.it.group510971.zimatskij.lesson04;

import java.io.FileNotFoundException;
import java.io.InputStream;

/*
Реализуйте сортировку слиянием для одномерного массива.
Сложность алгоритма должна быть не хуже, чем O(n log n)

Первая строка содержит число 1<=n<=10000,
вторая - массив A[1…n], содержащий натуральные числа, не превосходящие 10E9.
Необходимо отсортировать полученный массив.

Sample Input:
5
2 3 9 2 9
Sample Output:
2 2 3 9 9
*/
public class B_MergeSort {

  public static void main(String[] args) throws FileNotFoundException {
    InputStream stream = B_MergeSort.class.getResourceAsStream("dataB.txt");
    B_MergeSort instance = new B_MergeSort();
    // long startTime = System.currentTimeMillis();
    int[] result = instance.getMergeSort(stream);
    // long finishTime = System.currentTimeMillis();
    for (int index : result) {
      System.out.print(index + " ");
    }
  }

  int[] getMergeSort(InputStream stream) throws FileNotFoundException {
    var in = new java.util.Scanner(stream);
    int n = in.nextInt();
    int[] a = new int[n];
    for (int i = 0; i < n; i++) a[i] = in.nextInt();
    sort(a, new int[n], 0, n);
    return a;
  }

  static long sort(int[] a, int[] tmp, int l, int r) {
    if (r - l < 2) return 0;
    int m = (l + r) >>> 1;
    long pairs = sort(a, tmp, l, m) + sort(a, tmp, m, r);
    int i = l, j = m;
    for (int k = l; k < r; k++)
      if (j == r || i < m && a[i] <= a[j]) tmp[k] = a[i++];
      else {
        tmp[k] = a[j++];
        pairs += m - i;
      }
    System.arraycopy(tmp, l, a, l, r - l);
    return pairs;
  }
}
