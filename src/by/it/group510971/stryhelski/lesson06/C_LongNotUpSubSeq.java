package by.it.group510971.stryhelski.lesson06;

import java.io.*;
import java.util.*;

public class C_LongNotUpSubSeq {
    public static void main(String[] args) {
        var solver = new C_LongNotUpSubSeq();
        var result =
                solver.getNotUpSeqSize(C_LongNotUpSubSeq.class.getResourceAsStream("dataC.txt"));
        System.out.println(result);
        for (int i : solver.indices) System.out.print(i + " ");
        System.out.println();
    }

    int getNotUpSeqSize(InputStream stream) {
        Scanner in = new Scanner(stream);
        int[] a = new int[in.nextInt()];
        for (int i = 0; i < a.length; i++) a[i] = in.nextInt();
        int[] tails = new int[a.length], prev = new int[a.length];
        int size = 0;
        for (int i = 0; i < a.length; i++) {
            int lo = 0, hi = size;
            while (lo < hi) {
                int mid = (lo + hi) >>> 1;
                if (a[tails[mid]] >= a[i]) lo = mid + 1;
                else hi = mid;
            }
            prev[i] = lo == 0 ? -1 : tails[lo - 1];
            tails[lo] = i;
            if (lo == size) size++;
        }
        indices = new int[size];
        if (size > 0) {
            int i = tails[size - 1];
            for (int k = size - 1; k >= 0; k--) {
                indices[k] = i + 1;
                i = prev[i];
            }
        }
        return size;
    }

    private int[] indices;
}
