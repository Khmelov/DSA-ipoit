package by.it.group510971.bezruchko.lesson04;

import java.io.FileNotFoundException;
import java.io.InputStream;
import java.util.Scanner;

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
        //long startTime = System.currentTimeMillis();
        int[] result = instance.getMergeSort(stream);
        //long finishTime = System.currentTimeMillis();
        for (int index : result) {
            System.out.print(index + " ");
        }
    }

    int[] getMergeSort(InputStream stream) throws FileNotFoundException {
        //подготовка к чтению данных
        Scanner scanner = new Scanner(stream);
        //!!!!!!!!!!!!!!!!!!!!!!!!!     НАЧАЛО ЗАДАЧИ     !!!!!!!!!!!!!!!!!!!!!!!!!

        //размер массива
        int n = scanner.nextInt();
        //сам массив
        int[] a = new int[n];
        for (int i = 0; i < n; i++) {
            a[i] = scanner.nextInt();
            //System.out.println(a[i]); // отладочная печать — закомментирована, иначе ломает вывод под Sample Output
        }

        // тут ваше решение (реализуйте сортировку слиянием)
        // https://ru.wikipedia.org/wiki/Сортировка_слиянием

        // Сортируем весь массив сверху вниз (top-down merge sort) с рекурсией.
        mergeSort(a, 0, n - 1);

        //!!!!!!!!!!!!!!!!!!!!!!!!!     КОНЕЦ ЗАДАЧИ     !!!!!!!!!!!!!!!!!!!!!!!!!
        return a;
    }

    // Рекурсивная сортировка слиянием на отрезке [lo, hi] включительно
    private void mergeSort(int[] a, int lo, int hi) {
        if (lo >= hi) {
            return; // отрезок из 0 или 1 элемента уже отсортирован
        }
        int mid = lo + (hi - lo) / 2;
        mergeSort(a, lo, mid);        // сортируем левую половину
        mergeSort(a, mid + 1, hi);    // сортируем правую половину
        merge(a, lo, mid, hi);        // сливаем две отсортированные половины
    }

    // Слияние двух отсортированных частей a[lo..mid] и a[mid+1..hi] в один отсортированный отрезок
    private void merge(int[] a, int lo, int mid, int hi) {
        // временный буфер под весь сливаемый отрезок
        int[] tmp = new int[hi - lo + 1];
        int i = lo;        // указатель по левой половине
        int j = mid + 1;   // указатель по правой половине
        int k = 0;         // указатель по буферу

        // пока есть элементы в обеих половинах — берём меньший
        while (i <= mid && j <= hi) {
            if (a[i] <= a[j]) {
                tmp[k++] = a[i++];
            } else {
                tmp[k++] = a[j++];
            }
        }

        // дописываем остаток левой половины (если он есть)
        while (i <= mid) {
            tmp[k++] = a[i++];
        }

        // дописываем остаток правой половины (если он есть)
        while (j <= hi) {
            tmp[k++] = a[j++];
        }

        // копируем буфер обратно в исходный массив
        for (int t = 0; t < tmp.length; t++) {
            a[lo + t] = tmp[t];
        }
    }

}