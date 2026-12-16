package by.it.group510971.stryhelski.lesson08;

import java.io.*;
import java.util.*;

public class C_Stairs {
    public static void main(String[] args) {
        var solver = new C_Stairs();
        var result = solver.getMaxSum(C_Stairs.class.getResourceAsStream("dataC.txt"));
        System.out.println(result);
    }

    int getMaxSum(InputStream stream) {
        Scanner in = new Scanner(stream);
        int n = in.nextInt(), previous = 0, current = 0;
        while (n-- > 0) {
            int next = Math.max(previous, current) + in.nextInt();
            previous = current;
            current = next;
        }
        return current;
    }
}
