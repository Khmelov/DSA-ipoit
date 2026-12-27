package by.it.group510971.zimatskij.lesson08;

import java.io.FileNotFoundException;
import java.io.InputStream;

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

  int getMaxSum(InputStream stream) {
    var in = new java.util.Scanner(stream);
    int n = in.nextInt(), a = 0, b = 0;
    while (n-- > 0) {
      int c = Math.max(a, b) + in.nextInt();
      a = b;
      b = c;
    }
    return b;
  }

  public static void main(String[] args) throws FileNotFoundException {
    InputStream stream = C_Stairs.class.getResourceAsStream("dataC.txt");
    C_Stairs instance = new C_Stairs();
    int res = instance.getMaxSum(stream);
    System.out.println(res);
  }
}
