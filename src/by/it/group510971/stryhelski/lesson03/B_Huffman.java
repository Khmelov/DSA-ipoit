package by.it.group510971.stryhelski.lesson03;

import java.io.*;
import java.util.*;

public class B_Huffman {
    public static void main(String[] args) {
        var solver = new B_Huffman();
        var result = solver.decode(B_Huffman.class.getResourceAsStream("dataB.txt"));
        System.out.println(result);
    }

    String decode(InputStream stream) {
        Scanner in = new Scanner(stream);
        int count = in.nextInt(), length = in.nextInt();
        Map<String, Character> codes = new HashMap<>();
        while (count-- > 0) {
            char c = in.next().charAt(0);
            codes.put(in.next(), c);
        }
        String bits = in.next();
        StringBuilder decoded = new StringBuilder();
        int start = 0;
        for (int i = 1; i <= length; i++) {
            Character c = codes.get(bits.substring(start, i));
            if (c != null) {
                decoded.append(c);
                start = i;
            }
        }
        return decoded.toString();
    }
}
