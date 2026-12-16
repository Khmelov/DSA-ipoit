package by.it.group510971.stryhelski.lesson08;

import java.io.*;
import java.util.*;

public class B_Knapsack {
    public static void main(String[] args) {
        var solver = new B_Knapsack();
        var result = solver.getMaxWeight(B_Knapsack.class.getResourceAsStream("dataB.txt"));
        System.out.println(result);
    }

    int getMaxWeight(InputStream stream) {
        Scanner in = new Scanner(stream);
        int capacity = in.nextInt(), n = in.nextInt();
        int[] dp = new int[capacity + 1];
        while (n-- > 0) {
            int weight = in.nextInt();
            for (int w = capacity; w >= weight; w--)
                dp[w] = Math.max(dp[w], dp[w - weight] + weight);
        }
        return dp[capacity];
    }
}
