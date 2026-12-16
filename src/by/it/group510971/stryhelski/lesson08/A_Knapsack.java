package by.it.group510971.stryhelski.lesson08;

import java.io.*;
import java.util.*;

public class A_Knapsack {
    public static void main(String[] args) {
        var solver = new A_Knapsack();
        var result = solver.getMaxWeight(A_Knapsack.class.getResourceAsStream("dataA.txt"));
        System.out.println(result);
    }

    int getMaxWeight(InputStream stream) {
        Scanner in = new Scanner(stream);
        int capacity = in.nextInt(), n = in.nextInt();
        int[] dp = new int[capacity + 1];
        while (n-- > 0) {
            int weight = in.nextInt();
            for (int w = weight; w <= capacity; w++)
                dp[w] = Math.max(dp[w], dp[w - weight] + weight);
        }
        return dp[capacity];
    }
}
