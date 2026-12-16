package by.it.group510971.stryhelski.lesson04;

import java.io.*;
import java.util.*;

public class A_BinaryFind {
    public static void main(String[] args) {
        var solver = new A_BinaryFind();
        var result = solver.findIndex(A_BinaryFind.class.getResourceAsStream("dataA.txt"));
        for (int value : result) System.out.print(value + " ");
        System.out.println();
    }

    int[] findIndex(InputStream stream) {
        Scanner in = new Scanner(stream);
        int[] a = new int[in.nextInt()];
        for (int i = 0; i < a.length; i++) a[i] = in.nextInt();
        int[] result = new int[in.nextInt()];
        for (int i = 0; i < result.length; i++) {
            int x = in.nextInt(), lo = 0, hi = a.length;
            while (lo < hi) {
                int mid = (lo + hi) >>> 1;
                if (a[mid] < x) lo = mid + 1;
                else hi = mid;
            }
            result[i] = lo < a.length && a[lo] == x ? lo + 1 : -1;
        }
        return result;
    }
}
