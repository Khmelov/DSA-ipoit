package by.it.group510971.bezruchko.lesson03;

import java.io.FileNotFoundException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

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
        StringBuilder result = new StringBuilder();
        //прочитаем строку для кодирования из тестового файла
        Scanner scanner = new Scanner(inputStream);
        Integer count = scanner.nextInt();
        Integer length = scanner.nextInt();
        //!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!! НАЧАЛО ЗАДАЧИ !!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!1
        //тут запишите ваше решение

        // После nextInt() курсор стоит сразу после числа, но до перевода строки.
        // Съедаем остаток первой строки, чтобы дальше читать строки целиком.
        scanner.nextLine();

        // Таблица: код -> буква
        Map<String, Character> codeToLetter = new HashMap<>();

        for (int i = 0; i < count; i++) {
            String line = scanner.nextLine();          // например: "a: 0"
            char letter = line.charAt(0);              // буква
            int colon = line.indexOf(':');             // позиция двоеточия
            String code = line.substring(colon + 1).trim(); // код без пробела
            codeToLetter.put(code, letter);
        }

        // Последняя строка — закодированная строка
        String encoded = scanner.next();

        // Идём по битам и накапливаем текущий код.
        // Как только накопленный код есть в таблице — это очередная буква,
        // потому что код беспрефиксный: ни один код не является префиксом другого.
        StringBuilder currentCode = new StringBuilder();

        for (int i = 0; i < encoded.length(); i++) {
            currentCode.append(encoded.charAt(i));

            Character letter = codeToLetter.get(currentCode.toString());
            if (letter != null) {
                result.append(letter);
                currentCode.setLength(0); // начинаем накапливать следующий код
            }
        }

        //!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!! КОНЕЦ ЗАДАЧИ !!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!1
        return result.toString(); //01001100100111
    }


}