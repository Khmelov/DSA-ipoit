package by.it.group510971.zimatskij.lesson05;

import java.io.FileNotFoundException;
import java.io.InputStream;

/*
Видеорегистраторы и площадь 2.
Условие то же что и в задаче А.

        По сравнению с задачей A доработайте алгоритм так, чтобы
        1) он оптимально использовал время и память:
            - за стек отвечает элиминация хвостовой рекурсии
            - за сам массив отрезков - сортировка на месте
            - рекурсивные вызовы должны проводиться на основе 3-разбиения

        2) при поиске подходящих отрезков для точки реализуйте метод бинарного поиска
        для первого отрезка решения, а затем найдите оставшуюся часть решения
        (т.е. отрезков, подходящих для точки, может быть много)

    Sample Input:
    2 3
    0 5
    7 10
    1 6 11
    Sample Output:
    1 0 0

*/

public class C_QSortOptimized {

  public static void main(String[] args) throws FileNotFoundException {
    InputStream stream = C_QSortOptimized.class.getResourceAsStream("dataC.txt");
    C_QSortOptimized instance = new C_QSortOptimized();
    int[] result = instance.getAccessory2(stream);
    for (int index : result) {
      System.out.print(index + " ");
    }
  }

  int[] getAccessory2(InputStream stream) throws FileNotFoundException {
    var in = new java.util.Scanner(stream);
    int n = in.nextInt(), m = in.nextInt();
    int[] start = new int[n], end = new int[n], out = new int[m];
    for (int i = 0; i < n; i++) {
      int a = in.nextInt(), b = in.nextInt();
      start[i] = Math.min(a, b);
      end[i] = Math.max(a, b);
    }
    sort(start, 0, n - 1);
    sort(end, 0, n - 1);
    for (int i = 0; i < m; i++) {
      int x = in.nextInt();
      out[i] = bound(start, x, true) - bound(end, x, false);
    }
    return out;
  }

  // отрезок

  private int bound(int[] a, int x, boolean inclusive) {
    int l = 0, r = a.length;
    while (l < r) {
      int m = (l + r) >>> 1;
      if (a[m] < x || inclusive && a[m] == x) l = m + 1;
      else r = m;
    }
    return l;
  }

  private void swap(int[] a, int i, int j) {
    int x = a[i];
    a[i] = a[j];
    a[j] = x;
  }

  private void sort(int[] a, int l, int r) {
    while (l < r) {
      int pivot = a[java.util.concurrent.ThreadLocalRandom.current().nextInt(l, r + 1)],
          i = l,
          j = r;
      int k = l;
      while (k <= j) {
        if (a[k] < pivot) swap(a, k++, i++);
        else if (a[k] > pivot) swap(a, k, j--);
        else k++;
      }
      i--;
      j++;
      if (i - l < r - j) {
        sort(a, l, i);
        l = j;
      } else {
        sort(a, j, r);
        r = i;
      }
    }
  }
}
