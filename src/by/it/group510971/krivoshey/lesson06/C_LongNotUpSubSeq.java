package by.it.group510971.krivoshey.lesson06;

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

    private int[] indexes = new int[0]; //индексы найденной подпоследовательности (с 1)

    public static void main(String[] args) throws FileNotFoundException {
        InputStream stream = C_LongNotUpSubSeq.class.getResourceAsStream("dataC.txt");
        C_LongNotUpSubSeq instance = new C_LongNotUpSubSeq();
        int result = instance.getNotUpSeqSize(stream);
        System.out.println(result);
        for (int index : instance.indexes) {
            System.out.print(index + " ");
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
        //n до 1E5, поэтому решение за O(n^2) не подходит, нужно O(n log n).
        //last[k] - индекс элемента, которым заканчивается невозрастающая подпоследовательность
        //длины k+1. Из всех таких выгоднее та, у которой последний элемент наибольший.
        //Значения m[last[0]] >= m[last[1]] >= ... упорядочены, значит работает бинарный поиск
        int[] last = new int[n];
        int[] previous = new int[n];    //previous[i] - индекс элемента перед m[i] или -1
        int result = 0;
        for (int i = 0; i < n; i++) {
            //найдем первую позицию, где последний элемент меньше m[i]
            int left = 0;
            int right = result;
            while (left < right) {
                int middle = (left + right) >>> 1;
                if (m[last[middle]] >= m[i]) {
                    left = middle + 1;
                } else {
                    right = middle;
                }
            }
            previous[i] = left == 0 ? -1 : last[left - 1];
            last[left] = i;
            if (left == result) {
                result++;
            }
        }
        //восстановим ответ с конца по ссылкам на предыдущие элементы
        indexes = new int[result];
        int current = last[result - 1];
        for (int k = result - 1; k >= 0; k--) {
            indexes[k] = current + 1;
            current = previous[current];
        }

        //!!!!!!!!!!!!!!!!!!!!!!!!!     КОНЕЦ ЗАДАЧИ     !!!!!!!!!!!!!!!!!!!!!!!!!
        return result;
    }

}