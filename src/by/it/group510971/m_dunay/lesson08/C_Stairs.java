package by.it.group510971.m_dunay.lesson08;

import java.io.FileNotFoundException;
import java.io.InputStream;
import java.util.Scanner;

/*
Даны число 1<=n<=100 ступенек лестницы и
целые числа −10000<=a[1],…,a[n]<=10000, которыми помечены ступеньки.
Найдите максимальную сумму, которую можно получить, идя по лестнице
снизу вверх (от нулевой до n-й ступеньки), каждый раз поднимаясь на
одну или на две ступеньки.

Sample Input 1:
2
1 2
Sample Output 1:
3

Sample Input 2:
2
2 -1
Sample Output 2:
1

Sample Input 3:
3
-1 2 1
Sample Output 3:
3

*/

public class C_Stairs {

    int getMaxSum(InputStream stream ) {
        Scanner scanner = new Scanner(stream);
        int n=scanner.nextInt();
        int stairs[]=new int[n];
        for (int i = 0; i < n; i++) {
            stairs[i]=scanner.nextInt();
        }
        //!!!!!!!!!!!!!!!!!!!!!!!!!     НАЧАЛО ЗАДАЧИ     !!!!!!!!!!!!!!!!!!!!!!!!!
        int result = 0;

        //  Создаём массив динамического программирования размером n + 1.
        // В ячейке dp[i] храним максимальную сумму, с которой можно оказаться на i-й ступеньке
        // (где i = 0 — это старт перед лестницей, а i = n — последняя ступенька наверху).
        int[] dp = new int[n + 1];

        // Задаём начальные значения для старта (0) и первой ступеньки (1)
        dp[0] = 0; // На старте перед лестницей сумма равна 0
        dp[1] = stairs[0];  // На первую ступеньку можно попасть только одним шагом со старта

        // Последовательно вычисляем максимальную сумму для всех ступенек от 2-й до n-й
        for (int i = 2; i <= n; i++) {
            // Значение, написанное на текущей i-й ступеньке (в массиве stairs индекс i - 1)
            int currentStairValue = stairs[i - 1];

            // Вариант А: шагнуть на текущую ступеньку с предыдущей (i - 1)
            int fromOneStepBelow = dp[i - 1] + currentStairValue;

            // Вариант Б: перешагнуть через одну ступеньку со ступеньки (i - 2)
            int fromTwoStepsBelow = dp[i - 2] + currentStairValue;

            // Выбираем, откуда прийти выгоднее
            if (fromOneStepBelow > fromTwoStepsBelow) {
                dp[i] = fromOneStepBelow;
            } else {
                dp[i] = fromTwoStepsBelow;
            }
        }

        // По условию нужно дойти до самой верхней (n-й) ступеньки
        result = dp[n];




        //!!!!!!!!!!!!!!!!!!!!!!!!!     КОНЕЦ ЗАДАЧИ     !!!!!!!!!!!!!!!!!!!!!!!!!
        return result;
    }


    public static void main(String[] args) throws FileNotFoundException {
        InputStream stream = C_Stairs.class.getResourceAsStream("dataC.txt");
        C_Stairs instance = new C_Stairs();
        int res=instance.getMaxSum(stream);
        System.out.println(res);
    }

}
