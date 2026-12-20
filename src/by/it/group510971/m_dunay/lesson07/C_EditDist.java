package by.it.group510971.m_dunay.lesson07;

import java.io.FileNotFoundException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/*
Задача на программирование: расстояние Левенштейна
    https://ru.wikipedia.org/wiki/Расстояние_Левенштейна
    http://planetcalc.ru/1721/

Дано:
    Две данных непустые строки длины не более 100, содержащие строчные буквы латинского алфавита.

Необходимо:
    Решить задачу МЕТОДАМИ ДИНАМИЧЕСКОГО ПРОГРАММИРОВАНИЯ
    Итерационно вычислить алгоритм преобразования двух данных непустых строк
    Вывести через запятую редакционное предписание в формате:
     операция("+" вставка, "-" удаление, "~" замена, "#" копирование)
     символ замены или вставки

    Sample Input 1:
    ab
    ab
    Sample Output 1:
    #,#,

    Sample Input 2:
    short
    ports
    Sample Output 2:
    -s,~p,#,#,#,+s,

    Sample Input 3:
    distance
    editing
    Sample Output 2:
    +e,#,#,-s,#,~i,#,-c,~g,


    P.S. В литературе обычно действия редакционных предписаний обозначаются так:
    - D (англ. delete) — удалить,
    + I (англ. insert) — вставить,
    ~ R (replace) — заменить,
    # M (match) — совпадение.
*/


public class C_EditDist {

    String getDistanceEdinting(String one, String two) {
        //!!!!!!!!!!!!!!!!!!!!!!!!!     НАЧАЛО ЗАДАЧИ     !!!!!!!!!!!!!!!!!!!!!!!!!

        String result = "";
        int m = one.length();
        int n = two.length();

        // Создаём и инициализируем таблицу динамического программирования (m + 1) x (n + 1)
        int[][] d = new int[m + 1][n + 1];

        for (int i = 0; i <= m; i++) {
            d[i][0] = i; // Превращение префикса строки one в пустую строку (i удалений)
        }
        for (int j = 0; j <= n; j++) {
            d[0][j] = j; // Превращение пустой строки в префикс строки two (j вставок)
        }

        // Заполняем таблицу минимальных расстояний редактирования
        for (int i = 1; i <= m; i++) {
            for (int j = 1; j <= n; j++) {
                int replaceCost = (one.charAt(i - 1) == two.charAt(j - 1)) ? 0 : 1;

                int deleteOp = d[i - 1][j] + 1;
                int insertOp = d[i][j - 1] + 1;
                int replaceOp = d[i - 1][j - 1] + replaceCost;

                d[i][j] = Math.min(Math.min(deleteOp, insertOp), replaceOp);
            }
        }

        // Обратный проход по таблице от d[m][n] к d[0][0] для восстановления операций
        List<String> operations = new ArrayList<>();
        int i = m;
        int j = n;

        while (i > 0 || j > 0) {
            if (i > 0 && j > 0 && one.charAt(i - 1) == two.charAt(j - 1) && d[i][j] == d[i - 1][j - 1]) {
                // Символы совпали — копирование (#)
                operations.add("#");
                i--;
                j--;
            } else if (j > 0 && d[i][j] == d[i][j - 1] + 1) {
                // Переход пришёл слева — вставка символа из второй строки (+символ)
                operations.add("+" + two.charAt(j - 1));
                j--;
            } else if (i > 0 && j > 0 && d[i][j] == d[i - 1][j - 1] + 1) {
                // Переход пришёл по диагонали — замена на символ из второй строки (~символ)
                operations.add("~" + two.charAt(j - 1));
                i--;
                j--;
            } else if (i > 0 && d[i][j] == d[i - 1][j] + 1) {
                // Переход пришёл сверху — удаление символа из первой строки (-символ)
                operations.add("-" + one.charAt(i - 1));
                i--;
            }
        }

        // Разворачиваем список операций в прямом порядке и добавляем запятые
        StringBuilder sb = new StringBuilder();
        for (int k = operations.size() - 1; k >= 0; k--) {
            sb.append(operations.get(k)).append(",");
        }

        result = sb.toString();

        //!!!!!!!!!!!!!!!!!!!!!!!!!     КОНЕЦ ЗАДАЧИ     !!!!!!!!!!!!!!!!!!!!!!!!!
        return result;
    }


    public static void main(String[] args) throws FileNotFoundException {
        InputStream stream = C_EditDist.class.getResourceAsStream("dataABC.txt");
        C_EditDist instance = new C_EditDist();
        Scanner scanner = new Scanner(stream);
        System.out.println(instance.getDistanceEdinting(scanner.nextLine(),scanner.nextLine()));
        System.out.println(instance.getDistanceEdinting(scanner.nextLine(),scanner.nextLine()));
        System.out.println(instance.getDistanceEdinting(scanner.nextLine(),scanner.nextLine()));
    }

}