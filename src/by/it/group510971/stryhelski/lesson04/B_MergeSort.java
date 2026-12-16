package by.it.group510971.stryhelski.lesson04;

import java.io.*;
import java.util.*;

public class B_MergeSort {
    public static void main(String[] args) {
        var solver = new B_MergeSort();
        var result = solver.getMergeSort(B_MergeSort.class.getResourceAsStream("dataB.txt"));
        for (int value : result) System.out.print(value + " ");
        System.out.println();
    }

    int[] getMergeSort(InputStream stream) {
        Scanner in = new Scanner(stream);
        int[] a = new int[in.nextInt()];
        for (int i = 0; i < a.length; i++) a[i] = in.nextInt();
        sort(a, new int[a.length], 0, a.length);
        return a;
    }

    static long sort(int[] a, int[] tmp, int lo, int hi) {
        if (hi - lo < 2) return 0;
        int mid = (lo + hi) >>> 1;
        long count = sort(a, tmp, lo, mid) + sort(a, tmp, mid, hi);
        int i = lo, j = mid;
        for (int k = lo; k < hi; k++) {
            if (j == hi || i < mid && a[i] <= a[j]) tmp[k] = a[i++];
            else {
                tmp[k] = a[j++];
                count += mid - i;
            }
        }
        System.arraycopy(tmp, lo, a, lo, hi - lo);
        return count;
    }
}
