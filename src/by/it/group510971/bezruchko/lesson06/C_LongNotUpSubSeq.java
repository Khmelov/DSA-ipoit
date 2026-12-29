package by.it.group510971.bezruchko.lesson06;

import java.io.FileNotFoundException;
import java.io.InputStream;
import java.util.Scanner;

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

    private int[] notUpSeq;

    public static void main(String[] args) throws FileNotFoundException {
        InputStream stream = B_LongDivComSubSeq.class.getResourceAsStream("dataC.txt");
        C_LongNotUpSubSeq instance = new C_LongNotUpSubSeq();
        int result = instance.getNotUpSeqSize(stream);
        System.out.print(result);

        System.out.println();
        if (instance.notUpSeq != null) {
            for (int i = 0; i < instance.notUpSeq.length; i++) {
                if (i > 0) {
                    System.out.print(" ");
                }
                System.out.print(instance.notUpSeq[i]);
            }
        }
    }

    int getNotUpSeqSize(InputStream stream) throws FileNotFoundException {
        //подготовка к чтению данных
        Scanner scanner = new Scanner(stream);
        //!!!!!!!!!!!!!!!!!!!!!!!!!     НАЧАЛО ЗАДАЧИ     !!!!!!!!!!!!!!!!!!!!!!!!!
        //общая длина последовательности
        int n = scanner.nextInt();
        int[] m = new int[n];
        //читаем всю последовательность
        for (int i = 0; i < n; i++) {
            m[i] = scanner.nextInt();
        }
        //тут реализуйте логику задачи методами динамического программирования (!!!)
        int result = 0;

        // Для поиска наибольшей невозрастающей подпоследовательности
        // переходим к отрицательным значениям: -m[i].
        // Тогда невозрастающая последовательность m превращается
        // в неубывающую последовательность -m.
        int[] tails = new int[n];
        int[] tailsIndex = new int[n];
        int[] parent = new int[n];

        int length = 0;

        for (int i = 0; i < n; i++) {
            int value = -m[i];

            // upperBound: первый индекс, где tails[index] > value
            // это позволяет корректно обрабатывать равные элементы
            // для неубывающей подпоследовательности
            int pos = upperBound(tails, length, value);

            parent[i] = (pos > 0) ? tailsIndex[pos - 1] : -1;

            tails[pos] = value;
            tailsIndex[pos] = i;

            if (pos == length) {
                length++;
            }
        }

        result = length;

        // Восстанавливаем индексы найденной подпоследовательности
        int[] sequence = new int[length];
        int current = tailsIndex[length - 1];

        for (int k = length - 1; k >= 0; k--) {
            sequence[k] = current + 1; // индексы начинаются с 1
            current = parent[current];
        }

        notUpSeq = sequence;

        //!!!!!!!!!!!!!!!!!!!!!!!!!     КОНЕЦ ЗАДАЧИ     !!!!!!!!!!!!!!!!!!!!!!!!!
        return result;
    }

    private static int upperBound(int[] array, int length, int value) {
        int left = 0;
        int right = length;

        while (left < right) {
            int middle = (left + right) >>> 1;

            if (array[middle] <= value) {
                left = middle + 1;
            } else {
                right = middle;
            }
        }

        return left;
    }

}