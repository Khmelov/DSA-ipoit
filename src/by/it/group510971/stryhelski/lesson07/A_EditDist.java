package by.it.group510971.stryhelski.lesson07;

import java.util.*;

public class A_EditDist {
    public static void main(String[] args) {
        Scanner in = new Scanner(A_EditDist.class.getResourceAsStream("dataABC.txt"));
        var solver = new A_EditDist();
        while (in.hasNextLine())
            System.out.println(solver.getDistanceEdinting(in.nextLine(), in.nextLine()));
    }

    int getDistanceEdinting(String one, String two) {
        int n = one.length(), m = two.length();
        int[][] d = new int[n + 1][m + 1];
        for (int[] row : d) Arrays.fill(row, -1);
        return distance(one, two, n, m, d);
    }

    private int distance(String a, String b, int i, int j, int[][] d) {
        if (i == 0 || j == 0) return i + j;
        if (d[i][j] < 0) {
            int replace =
                    distance(a, b, i - 1, j - 1, d) + (a.charAt(i - 1) == b.charAt(j - 1) ? 0 : 1);
            int delete = distance(a, b, i - 1, j, d) + 1;
            int insert = distance(a, b, i, j - 1, d) + 1;
            d[i][j] = Math.min(replace, Math.min(delete, insert));
        }
        return d[i][j];
    }
}
