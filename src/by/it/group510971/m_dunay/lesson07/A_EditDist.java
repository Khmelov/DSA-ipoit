package by.it.group510971.m_dunay.lesson07;

import java.io.FileNotFoundException;
import java.io.InputStream;
import java.util.Scanner;

/*
Задача на программирование: расстояние Левенштейна
    https://ru.wikipedia.org/wiki/Расстояние_Левенштейна
    http://planetcalc.ru/1721/

Дано:
    Две данных непустые строки длины не более 100, содержащие строчные буквы латинского алфавита.

Необходимо:
    Решить задачу МЕТОДАМИ ДИНАМИЧЕСКОГО ПРОГРАММИРОВАНИЯ
    Рекурсивно вычислить расстояние редактирования двух данных непустых строк

    Sample Input 1:
    ab
    ab
    Sample Output 1:
    0

    Sample Input 2:
    short
    ports
    Sample Output 2:
    3

    Sample Input 3:
    distance
    editing
    Sample Output 3:
    5

*/

public class A_EditDist {


    int getDistanceEdinting(String one, String two) {
        //!!!!!!!!!!!!!!!!!!!!!!!!!     НАЧАЛО ЗАДАЧИ     !!!!!!!!!!!!!!!!!!!!!!!!!
        int m = one.length();
        int n = two.length();

        /* Создаём таблицу динамического программирования D размером (m + 1) x (n + 1)
        D[i][j] хранит минимальное число операций для превращения первых i символов строки one
        в первые j символов строки two*/
        int[][] d = new int[m + 1][n + 1];

        // Заполняем первый столбец (превращение префикса длины i в пустую строку — i удалений)
        for (int i = 0; i <= m; i++) {
            d[i][0] = i;
        }

        // Заполняем первую строку (превращение пустой строки в префикс длины j — j вставок)
        for (int j = 0; j <= n; j++) {
            d[0][j] = j;
        }

        // Заполняем остальную таблицу по рекуррентной формуле
        for (int i = 1; i <= m; i++) {
            for (int j = 1; j <= n; j++) {
                // Стоимость замены равна 0, если текущие символы совпадают, и 1, если различаются
                int cost = (one.charAt(i - 1) == two.charAt(j - 1)) ? 0 : 1;

                int deleteCost = d[i - 1][j] + 1;      // Удаление символа из первой строки
                int insertCost = d[i][j - 1] + 1;      // Вставка символа во вторую строку
                int replaceCost = d[i - 1][j - 1] + cost; // Замена (или совпадение) символов

                // Выбираем самый дешёвый из трёх вариантов
                d[i][j] = Math.min(Math.min(deleteCost, insertCost), replaceCost);
            }
        }

        int result = d[m][n];
        //!!!!!!!!!!!!!!!!!!!!!!!!!     КОНЕЦ ЗАДАЧИ     !!!!!!!!!!!!!!!!!!!!!!!!!
        return result;
    }


    public static void main(String[] args) throws FileNotFoundException {
        InputStream stream = A_EditDist.class.getResourceAsStream("dataABC.txt");
        A_EditDist instance = new A_EditDist();
        Scanner scanner = new Scanner(stream);
        System.out.println(instance.getDistanceEdinting(scanner.nextLine(), scanner.nextLine()));
        System.out.println(instance.getDistanceEdinting(scanner.nextLine(), scanner.nextLine()));
        System.out.println(instance.getDistanceEdinting(scanner.nextLine(), scanner.nextLine()));
    }
}
