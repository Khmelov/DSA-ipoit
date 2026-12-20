package by.it.group510971.m_dunay.lesson08;

import java.io.FileNotFoundException;
import java.io.InputStream;
import java.util.Scanner;

/*
Задача на программирование: рюкзак без повторов

Первая строка входа содержит целые числа
    1<=W<=100000     вместимость рюкзака
    1<=n<=300        число золотых слитков
                    (каждый можно использовать только один раз).
Следующая строка содержит n целых чисел, задающих веса каждого из слитков:
  0<=w[1]<=100000 ,..., 0<=w[n]<=100000

Найдите методами динамического программирования
максимальный вес золота, который можно унести в рюкзаке.

Sample Input:
10 3
1 4 8
Sample Output:
9

*/

public class B_Knapsack {

    int getMaxWeight(InputStream stream ) {
        //!!!!!!!!!!!!!!!!!!!!!!!!!     НАЧАЛО ЗАДАЧИ     !!!!!!!!!!!!!!!!!!!!!!!!!
        Scanner scanner = new Scanner(stream);
        int w=scanner.nextInt();
        int n=scanner.nextInt();
        int gold[]=new int[n];
        for (int i = 0; i < n; i++) {
            gold[i]=scanner.nextInt();
        }

        /* Создаём таблицу динамического программирования размером (n + 1) x (w + 1).
        В клетке dp[i][currentCapacity] будем хранить максимальный вес золота,
        который можно набрать, используя только первые i слитков при вместимости currentCapacity.*/
        int[][] dp = new int[n + 1][w + 1];

        // Перебираем слитки по одному (от 1-го до n-го)
        for (int i = 1; i <= n; i++) {
            // Вес текущего слитка (в массиве gold индексация с 0, поэтому берём i - 1)
            int ingotWeight = gold[i - 1];

            // Для текущего слитка проверяем все возможные вместимости рюкзака от 0 до w
            for (int currentCapacity = 0; currentCapacity <= w; currentCapacity++) {
                // не берём текущий слиток — результат остаётся таким же,
                // как при использовании предыдущих (i - 1) слитков для этой же вместимости
                int weightWithoutIngot = dp[i - 1][currentCapacity];

                // берем текущий слиток (если он помещается в рюкзак)
                if (ingotWeight <= currentCapacity) {
                    // Складываем вес текущего слитка и лучший результат для оставшегося места
                    // строго из предыдущей строки (i - 1), чтобы не использовать этот слиток повторно
                    int weightWithIngot = ingotWeight + dp[i - 1][currentCapacity - ingotWeight];

                    // Выбираем лучший из двух вариантов
                    if (weightWithIngot > weightWithoutIngot) {
                        dp[i][currentCapacity] = weightWithIngot;
                    } else {
                        dp[i][currentCapacity] = weightWithoutIngot;
                    }
                } else {
                    // Если слиток тяжелее текущей вместимости, взять его нельзя
                    dp[i][currentCapacity] = weightWithoutIngot;
                }
            }
        }

        // Итоговый ответ для всех n слитков и полной вместимости w лежит в правом нижнем углу таблицы
        int result = dp[n][w];
        //!!!!!!!!!!!!!!!!!!!!!!!!!     КОНЕЦ ЗАДАЧИ     !!!!!!!!!!!!!!!!!!!!!!!!!
        return result;
    }


    public static void main(String[] args) throws FileNotFoundException {
        InputStream stream = B_Knapsack.class.getResourceAsStream("dataB.txt");
        B_Knapsack instance = new B_Knapsack();
        int res=instance.getMaxWeight(stream);
        System.out.println(res);
    }

}
