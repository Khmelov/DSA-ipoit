package by.it.group510971.kolyadich.lesson06;

import java.io.FileNotFoundException;
import java.io.InputStream;
import java.util.Arrays;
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

    private int[] notUpSeqIndices = new int[0];

    public static void main(String[] args) throws FileNotFoundException {
        InputStream stream = C_LongNotUpSubSeq.class.getResourceAsStream("dataC.txt");
        C_LongNotUpSubSeq instance = new C_LongNotUpSubSeq();
        int result = instance.getNotUpSeqSize(stream);
        System.out.println(result);
        for (int i = 0; i < result; i++) {
            if (i > 0) {
                System.out.print(" ");
            }
            System.out.print(instance.notUpSeqIndices[i]);
        }
        System.out.println();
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
        //dp[i] - длина наибольшей невозрастающей подпоследовательности,
        //заканчивающейся в элементе m[i]. Переход:
        //dp[i] = 1 + max(dp[j]) для j < i и m[j] >= m[i].
        //Для быстрого поиска такого максимума значения сжимаются,
        //а дерево Фенвика хранит лучшие уже вычисленные значения dp.
        int[] dp = new int[n];
        int[] previous = new int[n];

        int[] values = m.clone();
        Arrays.sort(values);
        int valuesCount = 0;
        for (int value : values) {
            if (valuesCount == 0 || value != values[valuesCount - 1]) {
                values[valuesCount++] = value;
            }
        }

        //position - перевёрнутая координата значения после сжатия.
        //Благодаря такому порядку все допустимые предыдущие значения
        //(не меньшие m[i]) попадают в префикс дерева Фенвика.
        int[] treeLength = new int[valuesCount + 1];
        int[] treeIndex = new int[valuesCount + 1];
        int result = 0;
        int endIndex = -1;

        for (int i = 0; i < n; i++) {
            int rank = Arrays.binarySearch(values, 0, valuesCount, m[i]);
            int position = valuesCount - rank;

            int bestLength = 0;
            int bestIndex = -1;
            for (int pos = position; pos > 0; pos -= pos & -pos) {
                if (treeLength[pos] > bestLength) {
                    bestLength = treeLength[pos];
                    bestIndex = treeIndex[pos];
                }
            }

            dp[i] = bestLength + 1;
            previous[i] = bestIndex;

            for (int pos = position; pos <= valuesCount; pos += pos & -pos) {
                if (dp[i] > treeLength[pos]) {
                    treeLength[pos] = dp[i];
                    treeIndex[pos] = i;
                }
            }

            if (dp[i] > result) {
                result = dp[i];
                endIndex = i;
            }
        }

        //Восстановление индексов одной из наибольших подпоследовательностей.
        //Индексы сохраняются в порядке следования элементов и нумеруются с 1.
        notUpSeqIndices = new int[result];
        for (int pos = result - 1; pos >= 0; pos--) {
            notUpSeqIndices[pos] = endIndex + 1;
            endIndex = previous[endIndex];
        }

        //!!!!!!!!!!!!!!!!!!!!!!!!!     КОНЕЦ ЗАДАЧИ     !!!!!!!!!!!!!!!!!!!!!!!!!
        return result;
    }

}