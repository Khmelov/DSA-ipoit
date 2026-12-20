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
    Итерационно вычислить расстояние редактирования двух данных непустых строк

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

public class B_EditDist {


    int getDistanceEdinting(String one, String two) {
        //!!!!!!!!!!!!!!!!!!!!!!!!!     НАЧАЛО ЗАДАЧИ     !!!!!!!!!!!!!!!!!!!!!!!!!


        int result = 0;

        int m = one.length();
        int n = two.length();

        // Создаём таблицу динамического программирования размером (m + 1) x (n + 1)
        // d[i][j] хранит расстояние редактирования между первыми i символами строки one
        // и первыми j символами строки two
        int[][] d = new int[m + 1][n + 1];

        // Заполняем нулевой столбец: преобразование префикса длины i в пустую строку (i удалений)
        for (int i = 0; i <= m; i++) {
            d[i][0] = i;
        }

        // Заполняем нулевую строку: преобразование пустой строки в префикс длины j (j вставок)
        for (int j = 0; j <= n; j++) {
            d[0][j] = j;
        }

        // Итерационно заполняем все остальные клетки таблицы сверху вниз и слева направо
        for (int i = 1; i <= m; i++) {
            for (int j = 1; j <= n; j++) {
                // Определяем стоимость замены: 0, если текущие символы совпадают, иначе 1
                int replaceCost;
                if (one.charAt(i - 1) == two.charAt(j - 1)) {
                    replaceCost = 0;
                } else {
                    replaceCost = 1;
                }

                // Вычисляем стоимость трёх возможных операций редактирования
                int deleteOperation = d[i - 1][j] + 1;           // Удаление символа из строки one
                int insertOperation = d[i][j - 1] + 1;           // Вставка символа в строку one
                int replaceOperation = d[i - 1][j - 1] + replaceCost; // Замена (или совпадение)

                // Находим минимальную стоимость из трёх операций и записываем в текущую клетку
                int minCost = deleteOperation;
                if (insertOperation < minCost) {
                    minCost = insertOperation;
                }
                if (replaceOperation < minCost) {
                    minCost = replaceOperation;
                }

                d[i][j] = minCost;
            }
        }

        // Итоговое расстояние между полными строками находится в правом нижнем углу таблицы
        result = d[m][n];
        //!!!!!!!!!!!!!!!!!!!!!!!!!     КОНЕЦ ЗАДАЧИ     !!!!!!!!!!!!!!!!!!!!!!!!!
        return result;
    }


    public static void main(String[] args) throws FileNotFoundException {
        InputStream stream = B_EditDist.class.getResourceAsStream("dataABC.txt");
        B_EditDist instance = new B_EditDist();
        Scanner scanner = new Scanner(stream);
        System.out.println(instance.getDistanceEdinting(scanner.nextLine(), scanner.nextLine()));
        System.out.println(instance.getDistanceEdinting(scanner.nextLine(), scanner.nextLine()));
        System.out.println(instance.getDistanceEdinting(scanner.nextLine(), scanner.nextLine()));
    }

}