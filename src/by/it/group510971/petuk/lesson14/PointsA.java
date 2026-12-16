package by.it.group510971.petuk.lesson14;

import java.util.Scanner;

public class PointsA {

    static class DSU {
        int[] parent;
        int[] size;

        DSU(int n) {
            parent = new int[n];
            size = new int[n];
            for (int i = 0; i < n; i++) {
                parent[i] = i;
                size[i] = 1;
            }
        }

        int find(int x) {
            while (parent[x] != x) {
                parent[x] = parent[parent[x]];
                x = parent[x];
            }
            return x;
        }

        void union(int a, int b) {
            int ra = find(a), rb = find(b);
            if (ra == rb) return;
            if (size[ra] < size[rb]) { int t = ra; ra = rb; rb = t; }
            parent[rb] = ra;
            size[ra] += size[rb];
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        int D = scanner.nextInt();
        int N = scanner.nextInt();
        long[][] pts = new long[N][3];
        for (int i = 0; i < N; i++) {
            pts[i][0] = scanner.nextLong();
            pts[i][1] = scanner.nextLong();
            pts[i][2] = scanner.nextLong();
        }

        DSU dsu = new DSU(N);
        long d2 = (long) D * D;
        for (int i = 0; i < N; i++) {
            for (int j = i + 1; j < N; j++) {
                long dx = pts[i][0] - pts[j][0];
                long dy = pts[i][1] - pts[j][1];
                long dz = pts[i][2] - pts[j][2];
                if (dx * dx + dy * dy + dz * dz < d2) {
                    dsu.union(i, j);
                }
            }
        }

        int[] sizes = new int[N];
        int count = 0;
        for (int i = 0; i < N; i++) {
            if (dsu.find(i) == i) {
                sizes[count++] = dsu.size[i];
            }
        }

        for (int i = 1; i < count; i++) {
            int key = sizes[i];
            int j = i - 1;
            while (j >= 0 && sizes[j] < key) {
                sizes[j + 1] = sizes[j];
                j--;
            }
            sizes[j + 1] = key;
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < count; i++) {
            sb.append(sizes[i]);
            if (i < count - 1) sb.append(" ");
        }
        System.out.println(sb);
    }
}