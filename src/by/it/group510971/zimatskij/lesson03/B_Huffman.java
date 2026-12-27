package by.it.group510971.zimatskij.lesson03;

import java.io.FileNotFoundException;
import java.io.InputStream;

// Lesson 3. B_Huffman.
// Восстановите строку по её коду и беспрефиксному коду символов.

// В первой строке входного файла заданы два целых числа
// kk и ll через пробел — количество различных букв, встречающихся в строке,
// и размер получившейся закодированной строки, соответственно.
//
// В следующих kk строках записаны коды букв в формате "letter: code".
// Ни один код не является префиксом другого.
// Буквы могут быть перечислены в любом порядке.
// В качестве букв могут встречаться лишь строчные буквы латинского алфавита;
// каждая из этих букв встречается в строке хотя бы один раз.
// Наконец, в последней строке записана закодированная строка.
// Исходная строка и коды всех букв непусты.
// Заданный код таков, что закодированная строка имеет минимальный возможный размер.
//
//        Sample Input 1:
//        1 1
//        a: 0
//        0

//        Sample Output 1:
//        a

//        Sample Input 2:
//        4 14
//        a: 0
//        b: 10
//        c: 110
//        d: 111
//        01001100100111

//        Sample Output 2:
//        abacabad

public class B_Huffman {

  public static void main(String[] args) throws FileNotFoundException {
    InputStream inputStream = B_Huffman.class.getResourceAsStream("dataB.txt");
    B_Huffman instance = new B_Huffman();
    String result = instance.decode(inputStream);
    System.out.println(result);
  }

  String decode(InputStream inputStream) throws FileNotFoundException {
    var in = new java.util.Scanner(inputStream);
    int n = in.nextInt();
    in.nextInt();
    var table = new java.util.HashMap<String, Character>();
    while (n-- > 0) {
      char c = in.next().charAt(0);
      table.put(in.next(), c);
    }
    StringBuilder text = new StringBuilder(), prefix = new StringBuilder();
    for (char bit : in.next().toCharArray()) {
      Character c = table.get(prefix.append(bit).toString());
      if (c != null) {
        text.append(c);
        prefix.setLength(0);
      }
    }
    return text.toString();
  }
}
