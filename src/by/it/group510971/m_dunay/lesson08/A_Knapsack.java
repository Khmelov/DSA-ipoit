package by.it.group510971.m_dunay.lesson08;

import java.io.FileNotFoundException;
import java.io.InputStream;
import java.util.Scanner;

/*
Задача на программирование: рюкзак с повторами

Первая строка входа содержит целые числа
    1<=W<=100000     вместимость рюкзака
    1<=n<=300        сколько есть вариантов золотых слитков
                     (каждый можно использовать множество раз).
Следующая строка содержит n целых чисел, задающих веса слитков:
  0<=w[1]<=100000 ,..., 0<=w[n]<=100000

Найдите методами динамического программирования
максимальный вес золота, который можно унести в рюкзаке.


Sample Input:
10 3
1 4 8
Sample Output:
10

Sample Input 2:

15 3
2 8 16
Sample Output 2:
14

*/

public class A_Knapsack {

    int getMaxWeight(InputStream stream ) {
        //!!!!!!!!!!!!!!!!!!!!!!!!!     НАЧАЛО ЗАДАЧИ     !!!!!!!!!!!!!!!!!!!!!!!!!
        Scanner scanner = new Scanner(stream);
        int w=scanner.nextInt();
        int n=scanner.nextInt();
        int gold[]=new int[n];
        for (int i = 0; i < n; i++) {
            gold[i]=scanner.nextInt();
        }


        // Создаём массив динамического программирования размером w + 1.
        // В ячейке dp[currentCapacity] будем хранить максимальный вес золота,
        // который можно унести в рюкзаке вместимостью currentCapacity.
        int[] dp = new int[w + 1];

        // Для рюкзака вместимостью 0 максимальный вес равен 0
        dp[0] = 0;

        // перебираем все возможные вместимости рюкзака от 1 до w
        for (int currentCapacity = 1; currentCapacity <= w; currentCapacity++) {
            // Изначально лучший результат для текущей вместимости равен 0
            int bestWeight = 0;

            // Пробуем положить в рюкзак каждый из n доступных типов слитков
            for (int i = 0; i < n; i++) {
                int ingotWeight = gold[i];

                // Если слиток помещается в рюкзак текущей вместимости
                if (ingotWeight <= currentCapacity) {
                    // Считаем общий вес: вес этого слитка + лучший результат для оставшегося места
                    int candidateWeight = ingotWeight + dp[currentCapacity - ingotWeight];

                    // Если получили вес больше прежнего максимума — запоминаем его
                    if (candidateWeight > bestWeight) {
                        bestWeight = candidateWeight;
                    }
                }
            }

            // Фиксируем лучший найденный вес для вместимости currentCapacity
            dp[currentCapacity] = bestWeight;
        }

        // Итоговый ответ для полной вместимости рюкзака w лежит в последней ячейке
        int result = dp[w];

        //!!!!!!!!!!!!!!!!!!!!!!!!!     КОНЕЦ ЗАДАЧИ     !!!!!!!!!!!!!!!!!!!!!!!!!
        return result;
    }


    public static void main(String[] args) throws FileNotFoundException {
        InputStream stream = A_Knapsack.class.getResourceAsStream("dataA.txt");
        A_Knapsack instance = new A_Knapsack();
        int res=instance.getMaxWeight(stream);
        System.out.println(res);
    }
}
