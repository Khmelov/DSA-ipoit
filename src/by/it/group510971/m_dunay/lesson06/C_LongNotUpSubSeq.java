package by.it.group510971.m_dunay.lesson06;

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
        InputStream stream = B_LongDivComSubSeq.class.getResourceAsStream("dataC.txt");
        C_LongNotUpSubSeq instance = new C_LongNotUpSubSeq();
        int result = instance.getNotUpSeqSize(stream);
        System.out.print(result);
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

        // tailIndices[len] хранит индекс элемента из массива m, которым заканчивается
        // наилучшая (с максимально возможным последним числом) невозрастающая подпоследовательность длины len
        int[] tailIndices = new int[n + 1];

        // prev[i] хранит индекс предыдущего элемента в подпоследовательности для элемента m[i]
        int[] prev = new int[n];

        // Находим максимальную длину и заполняем связи предков за O(n log n)
        for (int i = 0; i < n; i++) {
            // Бинарным поиском ищем первую позицию len (от 1 до result),
            // где последний элемент цепочки строго меньше текущего числа m[i]
            int low = 1;
            int high = result;
            while (low <= high) {
                int mid = low + (high - low) / 2;
                if (m[tailIndices[mid]] >= m[i]) {
                    low = mid + 1;
                } else {
                    high = mid - 1;
                }
            }

            // low — это длина новой подпоследовательности, оканчивающейся на m[i]
            int newLength = low;

            // Запоминаем индекс предыдущего элемента цепочки (если длина > 1)
            prev[i] = (newLength > 1) ? tailIndices[newLength - 1] : -1;

            // Обновляем хвост для подпоследовательности длины newLength
            tailIndices[newLength] = i;

            // Если собрали цепочку длиннее прежнего максимума — обновляем result
            if (newLength > result) {
                result = newLength;
            }
        }

        // Восстанавливаем сами индексы ответа (нумерация с 1) с конца к началу
        int[] answerIndices = new int[result];
        int currentIndex = tailIndices[result];
        for (int k = result - 1; k >= 0; k--) {
            answerIndices[k] = currentIndex + 1;
            currentIndex = prev[currentIndex];
        }

        //!!!!!!!!!!!!!!!!!!!!!!!!!     КОНЕЦ ЗАДАЧИ     !!!!!!!!!!!!!!!!!!!!!!!!!
        return result;
    }

}