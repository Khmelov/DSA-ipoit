package by.it.group510971.stryhelski.lesson05;

import java.io.*;
import java.util.*;

public class B_CountSort {
    public static void main(String[] args) {
        var solver = new B_CountSort();
        var result = solver.countSort(B_CountSort.class.getResourceAsStream("dataB.txt"));
        for (int value : result) System.out.print(value + " ");
        System.out.println();
    }

    int[] countSort(InputStream stream) {
        Scanner in = new Scanner(stream);
        int[] a = new int[in.nextInt()];
        for (int i = 0; i < a.length; i++) a[i] = in.nextInt();
        int[] count = new int[11];
        for (int x : a) count[x]++;
        int i = 0;
        for (int x = 0; x < count.length; x++) while (count[x]-- > 0) a[i++] = x;
        return a;
    }
}
