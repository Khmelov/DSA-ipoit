package by.it.group510971.stryhelski.lesson06;

import java.io.*;
import java.util.*;

public class A_LIS {
    public static void main(String[] args) {
        var solver = new A_LIS();
        var result = solver.getSeqSize(A_LIS.class.getResourceAsStream("dataA.txt"));
        System.out.println(result);
    }

    int getSeqSize(InputStream stream) {
        Scanner in = new Scanner(stream);
        int[] a = new int[in.nextInt()];
        for (int i = 0; i < a.length; i++) a[i] = in.nextInt();
        int[] tails = new int[a.length];
        int size = 0;
        for (int x : a) {
            int pos = Arrays.binarySearch(tails, 0, size, x);
            if (pos < 0) pos = -pos - 1;
            tails[pos] = x;
            if (pos == size) size++;
        }
        return size;
    }
}
