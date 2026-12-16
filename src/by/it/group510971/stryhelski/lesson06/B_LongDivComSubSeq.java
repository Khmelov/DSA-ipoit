package by.it.group510971.stryhelski.lesson06;

import java.io.*;
import java.util.*;

public class B_LongDivComSubSeq {
    public static void main(String[] args) {
        var solver = new B_LongDivComSubSeq();
        var result =
                solver.getDivSeqSize(B_LongDivComSubSeq.class.getResourceAsStream("dataB.txt"));
        System.out.println(result);
    }

    int getDivSeqSize(InputStream stream) {
        Scanner in = new Scanner(stream);
        int[] a = new int[in.nextInt()];
        for (int i = 0; i < a.length; i++) a[i] = in.nextInt();
        int[] dp = new int[a.length];
        int best = 0;
        for (int i = 0; i < a.length; i++) {
            dp[i] = 1;
            for (int j = 0; j < i; j++) if (a[i] % a[j] == 0) dp[i] = Math.max(dp[i], dp[j] + 1);
            best = Math.max(best, dp[i]);
        }
        return best;
    }
}
