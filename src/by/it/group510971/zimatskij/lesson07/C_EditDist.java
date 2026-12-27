package by.it.group510971.zimatskij.lesson07;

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
    int[][] d = B_EditDist.table(one, two);
    int i = one.length(), j = two.length();
    var ops = new java.util.ArrayDeque<String>();
    while (i + j > 0) {
      if (i > 0 && j > 0 && one.charAt(i - 1) == two.charAt(j - 1)) {
        ops.push("#,");
        i--;
        j--;
      } else if (i > 0 && d[i][j] == d[i - 1][j] + 1) ops.push("-" + one.charAt(--i) + ",");
      else if (j > 0 && d[i][j] == d[i][j - 1] + 1) ops.push("+" + two.charAt(--j) + ",");
      else {
        ops.push("~" + two.charAt(--j) + ",");
        i--;
      }
    }
    return String.join("", ops);
  }

  public static void main(String[] args) throws FileNotFoundException {
    InputStream stream = C_EditDist.class.getResourceAsStream("dataABC.txt");
    C_EditDist instance = new C_EditDist();
    Scanner scanner = new Scanner(stream);
    System.out.println(instance.getDistanceEdinting(scanner.nextLine(), scanner.nextLine()));
    System.out.println(instance.getDistanceEdinting(scanner.nextLine(), scanner.nextLine()));
    System.out.println(instance.getDistanceEdinting(scanner.nextLine(), scanner.nextLine()));
  }
}
