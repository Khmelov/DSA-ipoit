package by.it.group510971.bruyevich.lesson14;

import java.util.*;

public class PointsA {
    private static int find(int[] p, int x) {
        while (p[x] != x) {
            p[x] = p[p[x]];
            x = p[x];
        }
        return x;
    }

    private static void union(int[] p, int[] size, int a, int b) {
        a = find(p, a);
        b = find(p, b);
        if (a == b) return;
        if (size[a] < size[b]) {
            int t = a;
            a = b;
            b = t;
        }
        p[b] = a;
        size[a] += size[b];
    }

    public static void main(String[] args) {
        Scanner in = new Scanner(System.in);
        if (!in.hasNextInt()) return;
        int distance = in.nextInt(), n = in.nextInt();
        int[][] points = new int[n][3];
        for (int i = 0; i < n; i++) for (int j = 0; j < 3; j++) points[i][j] = in.nextInt();
        int[] p = new int[n], size = new int[n];
        for (int i = 0; i < n; i++) {
            p[i] = i;
            size[i] = 1;
        }
        long limit = (long) distance * distance;
        for (int i = 0; i < n; i++)
            for (int j = 0; j < i; j++) {
                long dx = points[i][0] - points[j][0], dy = points[i][1] - points[j][1], dz = points[i][2] - points[j][2];
                if (dx * dx + dy * dy + dz * dz < limit) union(p, size, i, j);
            }
        List<Integer> groups = new ArrayList<>();
        for (int i = 0; i < n; i++) if (find(p, i) == i) groups.add(size[i]);
        groups.sort(Comparator.reverseOrder());
        print(groups);
    }

    static void print(List<Integer> groups) {
        StringJoiner out = new StringJoiner(" ");
        for (int v : groups) out.add(String.valueOf(v));
        System.out.println(out);
    }
}
