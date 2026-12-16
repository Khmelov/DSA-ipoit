package by.it.group510971.petuk.lesson14;

import java.util.Scanner;

public class StatesHanoiTowerC {

    static int[] stackA, stackB, stackC;
    static int sizeA, sizeB, sizeC;
    static int[] parent, sz;
    static int[] countByMax;
    static int step;

    static int find(int x) {
        while (parent[x] != x) {
            parent[x] = parent[parent[x]];
            x = parent[x];
        }
        return x;
    }

    static void union(int a, int b) {
        int ra = find(a), rb = find(b);
        if (ra == rb) return;
        if (sz[ra] < sz[rb]) { int t = ra; ra = rb; rb = t; }
        parent[rb] = ra;
        sz[ra] += sz[rb];
    }

    static void registerState() {
        int max = Math.max(sizeA, Math.max(sizeB, sizeC));
        countByMax[max]++;
        step++;
    }

    static void move(int from, int to) {
        int disk;
        if (from == 0) disk = stackA[--sizeA];
        else if (from == 1) disk = stackB[--sizeB];
        else disk = stackC[--sizeC];

        if (to == 0) stackA[sizeA++] = disk;
        else if (to == 1) stackB[sizeB++] = disk;
        else stackC[sizeC++] = disk;

        registerState();
    }

    static void hanoi(int n, int from, int to, int aux) {
        if (n == 0) return;
        hanoi(n - 1, from, aux, to);
        move(from, to);
        hanoi(n - 1, aux, to, from);
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        int N = scanner.nextInt();

        stackA = new int[N];
        stackB = new int[N];
        stackC = new int[N];
        for (int i = 0; i < N; i++) stackA[i] = N - i;
        sizeA = N;
        sizeB = 0;
        sizeC = 0;

        int totalSteps = (1 << N) - 1;
        parent = new int[totalSteps];
        sz = new int[totalSteps];
        for (int i = 0; i < totalSteps; i++) {
            parent[i] = i;
            sz[i] = 1;
        }

        countByMax = new int[N + 1];
        step = 0;
        hanoi(N, 0, 1, 2);


        int[] compSizes = new int[N];
        int count = 0;
        for (int m = 0; m <= N; m++) {
            if (countByMax[m] > 0) compSizes[count++] = countByMax[m];
        }

        for (int i = 1; i < count; i++) {
            int key = compSizes[i];
            int j = i - 1;
            while (j >= 0 && compSizes[j] > key) {
                compSizes[j + 1] = compSizes[j];
                j--;
            }
            compSizes[j + 1] = key;
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < count; i++) {
            sb.append(compSizes[i]);
            if (i < count - 1) sb.append(" ");
        }
        System.out.println(sb);
    }
}