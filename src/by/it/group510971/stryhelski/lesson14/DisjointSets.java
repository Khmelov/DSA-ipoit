package by.it.group510971.stryhelski.lesson14;

import java.util.*;

public class DisjointSets {

    // У корня хранится размер со знаком минус.
    private final int[] parent;

    DisjointSets(int n) {
        parent = new int[n];
        Arrays.fill(parent, -1);
    }

    int find(int x) {
        if (parent[x] < 0) return x;
        return parent[x] = find(parent[x]);
    }

    void union(int a, int b) {
        a = find(a);
        b = find(b);
        if (a == b) return;
        if (parent[a] > parent[b]) {
            int temp = a;
            a = b;
            b = temp;
        }
        parent[a] += parent[b];
        parent[b] = a;
    }

    void printSizes(boolean ascending) {
        int[] sizes = new int[parent.length];
        int count = 0;
        for (int p : parent) if (p < 0) sizes[count++] = -p;
        Arrays.sort(sizes, 0, count);
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < count; i++) {
            if (i > 0) out.append(' ');
            out.append(sizes[ascending ? i : count - i - 1]);
        }
        System.out.println(out);
    }
}
