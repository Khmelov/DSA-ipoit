package by.it.group510971.zimatskij.lesson06;

import java.io.FileNotFoundException;
import java.io.InputStream;

/*
Задача на программирование: наибольшая невозростающая подпоследовательность

Дано:
    целое число 1<=n<=1E5 ( ОБРАТИТЕ ВНИМАНИЕ НА РАЗМЕРНОСТЬ! )
    массив A[1…n] натуральных чисел, не превосходящих 2E9.

Необходимо:
    Выведите максимальное 1<=k<=n, для которого гарантированно найдётся
    подпоследовательность индексов i[1]<i[2]<…<i[k] <= длины k,
    для которой каждый элемент A[i[k]] не больше любого предыдущего
    т.е. для всех 1<=j<k, A[i[j]]>=A[i[j+1]].

    В первой строке выведите её длину k,
    во второй - её индексы i[1]<i[2]<…<i[k]
    соблюдая A[i[1]]>=A[i[2]]>= ... >=A[i[n]].

    (индекс начинается с 1)

Решить задачу МЕТОДАМИ ДИНАМИЧЕСКОГО ПРОГРАММИРОВАНИЯ

    Sample Input:
    5
    5 3 4 4 2

    Sample Output:
    4
    1 3 4 5
*/

public class C_LongNotUpSubSeq {

  public static void main(String[] args) throws FileNotFoundException {
    InputStream stream = C_LongNotUpSubSeq.class.getResourceAsStream("dataC.txt");
    C_LongNotUpSubSeq instance = new C_LongNotUpSubSeq();
    instance.getNotUpSeqSize(stream);
  }

  int getNotUpSeqSize(InputStream stream) throws FileNotFoundException {
    var in = new java.util.Scanner(stream);
    int n = in.nextInt();
    int[] a = new int[n];
    for (int i = 0; i < n; i++) a[i] = in.nextInt();
    int[] tails = new int[n], prev = new int[n];
    int size = 0;
    for (int i = 0; i < n; i++) {
      int l = 0, r = size;
      while (l < r) {
        int m = (l + r) >>> 1;
        if (a[tails[m]] >= a[i]) l = m + 1;
        else r = m;
      }
      prev[i] = l == 0 ? -1 : tails[l - 1];
      tails[l] = i;
      if (l == size) size++;
    }
    int[] indices = new int[size];
    if (size > 0) {
      int k = tails[size - 1];
      for (int i = size - 1; i >= 0; i--) {
        indices[i] = k + 1;
        k = prev[k];
      }
    }
    System.out.println(size);
    for (int x : indices) System.out.print(x + " ");
    return size;
  }
}
