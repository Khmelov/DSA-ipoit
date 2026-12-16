package by.it.group510971.stryhelski.lesson07;

import java.util.*;

public class C_EditDist {
    public static void main(String[] args) {
        Scanner in = new Scanner(C_EditDist.class.getResourceAsStream("dataABC.txt"));
        var solver = new C_EditDist();
        while (in.hasNextLine())
            System.out.println(solver.getDistanceEdinting(in.nextLine(), in.nextLine()));
    }

    String getDistanceEdinting(String one, String two) {
        int n = one.length(), m = two.length();
        int[][] d = new int[n + 1][m + 1];
        for (int i = 0; i <= n; i++) d[i][0] = i;
        for (int j = 0; j <= m; j++) d[0][j] = j;
        for (int i = 1; i <= n; i++)
            for (int j = 1; j <= m; j++) {
                int replace = d[i - 1][j - 1] + (one.charAt(i - 1) == two.charAt(j - 1) ? 0 : 1);
                d[i][j] = Math.min(replace, 1 + Math.min(d[i - 1][j], d[i][j - 1]));
            }
        Deque<String> ops = new ArrayDeque<>();
        while (n > 0 || m > 0) {
            if (n > 0 && m > 0 && one.charAt(n - 1) == two.charAt(m - 1)) {
                ops.push("#,");
                n--;
                m--;
            } else if (n > 0 && d[n][m] == 1 + d[n - 1][m]) ops.push("-" + one.charAt(--n) + ",");
            else if (m > 0 && d[n][m] == 1 + d[n][m - 1]) ops.push("+" + two.charAt(--m) + ",");
            else {
                ops.push("~" + two.charAt(--m) + ",");
                n--;
            }
        }
        return String.join("", ops);
    }
}
