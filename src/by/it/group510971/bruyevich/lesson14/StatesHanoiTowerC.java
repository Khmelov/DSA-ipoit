package by.it.group510971.bruyevich.lesson14;

import java.util.Arrays;
import java.util.Scanner;

public class StatesHanoiTowerC {
    private static int[] heights;
    private static int[] counts;
    private static int n;

    public static void main(String[] args) {
        Scanner in = new Scanner(System.in);
        if (!in.hasNextInt()) return;
        n = in.nextInt();
        if (n < 1) {
            System.out.println();
            return;
        }
        heights = new int[3];
        heights[0] = n;
        counts = new int[n + 1];
        solve(n, 0, 1, 2);
        Arrays.sort(counts);
        StringBuilder out = new StringBuilder();
        for (int c : counts)
            if (c > 0) {
                if (out.length() > 0) out.append(' ');
                out.append(c);
            }
        System.out.println(out);
    }

    private static void solve(int disks, int from, int to, int spare) {
        if (disks == 0) return;
        solve(disks - 1, from, spare, to);
        heights[from]--;
        heights[to]++;
        counts[Math.max(heights[0], Math.max(heights[1], heights[2]))]++;
        solve(disks - 1, spare, to, from);
    }
}
