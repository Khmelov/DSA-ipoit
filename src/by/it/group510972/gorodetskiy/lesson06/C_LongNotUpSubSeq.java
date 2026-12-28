package by.it.group510972.gorodetskiy.lesson06;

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

    public static void main(String[] args) throws FileNotFoundException {
        InputStream stream = C_LongNotUpSubSeq.class.getResourceAsStream("dataC.txt");
        int[] indices = indices(stream);
        System.out.println(indices.length);
        java.util.StringJoiner output = new java.util.StringJoiner(" ");
        for (int index : indices) output.add(Integer.toString(index));
        System.out.println(output);
    }

    int getNotUpSeqSize(InputStream stream) throws FileNotFoundException {
        return indices(stream).length;
    }

    private static int[] indices(InputStream stream) {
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
        int[] ends = new int[n], previous = new int[n];
        int length = 0;
        for (int i = 0; i < n; i++) {
            int low = 0, high = length;
            while (low < high) {
                int mid = low + (high - low) / 2;
                if (m[ends[mid]] >= m[i]) low = mid + 1;
                else high = mid;
            }
            previous[i] = low == 0 ? -1 : ends[low - 1];
            ends[low] = i;
            if (low == length) length++;
        }
        int[] result = new int[length];
        if (length == 0) return result;
        for (int i = length - 1, current = ends[i]; i >= 0; i--, current = previous[current]) {
            result[i] = current + 1;
        }


        //!!!!!!!!!!!!!!!!!!!!!!!!!     КОНЕЦ ЗАДАЧИ     !!!!!!!!!!!!!!!!!!!!!!!!!
        return result;
    }

}
