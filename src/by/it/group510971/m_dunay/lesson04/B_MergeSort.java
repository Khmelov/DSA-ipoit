package by.it.group510971.m_dunay.lesson04;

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
            System.out.println(a[i]);
        }

        // тут ваше решение (реализуйте сортировку слиянием)
        // https://ru.wikipedia.org/wiki/Сортировка_слиянием

        // Запускаем рекурсивную сортировку слиянием
        if (n > 1) {
            mergeSort(a, 0, n - 1);
        }


        //!!!!!!!!!!!!!!!!!!!!!!!!!     КОНЕЦ ЗАДАЧИ     !!!!!!!!!!!!!!!!!!!!!!!!!
        return a;
    }

    private void mergeSort(int[] a, int left, int right) {
        if (left >= right) {
            return; // Базовый случай: подмассив из 1 элемента уже отсортирован
        }

        int mid = left + (right - left) / 2;

        // 1. Делим массив пополам и сортируем каждую часть
        mergeSort(a, left, mid);
        mergeSort(a, mid + 1, right);

        // 2. Сливаем две отсортированные половины обратно в массив
        merge(a, left, mid, right);
    }

    private void merge(int[] a, int left, int mid, int right) {
        int[] temp = new int[right - left + 1];
        int i = left;      // указатель на начало левой половины
        int j = mid + 1;   // указатель на начало правой половины
        int k = 0;         // указатель для временного массива temp

        // Сравниваем элементы из обеих половин и записываем меньший
        while (i <= mid && j <= right) {
            if (a[i] <= a[j]) {
                temp[k++] = a[i++];
            } else {
                temp[k++] = a[j++];
            }
        }

        // Копируем оставшиеся элементы левой половины (если есть)
        while (i <= mid) {
            temp[k++] = a[i++];
        }

        // Копируем оставшиеся элементы правой половины (если есть)
        while (j <= right) {
            temp[k++] = a[j++];
        }

        // Переносим отсортированный отрезок из temp обратно в исходный массив a
        System.arraycopy(temp, 0, a, left, temp.length);
    }

}
