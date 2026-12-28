package by.it.group510971.krivoshey.lesson04;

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
        }

        // https://ru.wikipedia.org/wiki/Сортировка_слиянием
        mergeSort(a, new int[n], 0, n - 1);
        //!!!!!!!!!!!!!!!!!!!!!!!!!     КОНЕЦ ЗАДАЧИ     !!!!!!!!!!!!!!!!!!!!!!!!!
        return a;
    }

    //сортирует отрезок a[left..right], buffer - общий вспомогательный массив
    private void mergeSort(int[] a, int[] buffer, int left, int right) {
        if (left >= right) {
            return;
        }
        int middle = (left + right) >>> 1;
        mergeSort(a, buffer, left, middle);
        mergeSort(a, buffer, middle + 1, right);
        merge(a, buffer, left, middle, right);
    }

    //сливает отсортированные половины a[left..middle] и a[middle+1..right]
    private void merge(int[] a, int[] buffer, int left, int middle, int right) {
        System.arraycopy(a, left, buffer, left, right - left + 1);
        int i = left;
        int j = middle + 1;
        for (int k = left; k <= right; k++) {
            if (j > right || (i <= middle && buffer[i] <= buffer[j])) {
                a[k] = buffer[i++];
            } else {
                a[k] = buffer[j++];
            }
        }
    }

}
