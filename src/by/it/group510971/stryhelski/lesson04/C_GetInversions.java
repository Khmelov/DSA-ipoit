package by.it.group510971.stryhelski.lesson04;

import java.io.*;
import java.util.*;

public class C_GetInversions {
    public static void main(String[] args) {
        var solver = new C_GetInversions();
        var result =
                solver.count(new Scanner(C_GetInversions.class.getResourceAsStream("dataC.txt")));
        System.out.println(result);
    }

    int calc(InputStream stream) {
        Scanner in = new Scanner(stream);
        return Math.toIntExact(count(in));
    }

    private long count(Scanner in) {
        int[] a = new int[in.nextInt()];
        for (int i = 0; i < a.length; i++) a[i] = in.nextInt();
        return B_MergeSort.sort(a, new int[a.length], 0, a.length);
    }
}
