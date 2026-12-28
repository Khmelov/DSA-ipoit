package by.it.group510972.gorodetskiy.lesson14;

import java.util.Arrays;
import java.util.StringJoiner;

final class DisjointSets {
    private final int[] parent;
    private final int[] size;

    DisjointSets(int count) {
        parent = new int[count];
        size = new int[count];
        for (int i = 0; i < count; i++) parent[i] = i;
        Arrays.fill(size, 1);
    }

    int find(int index) {
        while (index != parent[index]) {
            parent[index] = parent[parent[index]];
            index = parent[index];
        }
        return index;
    }

    void union(int a, int b) {
        a = find(a);
        b = find(b);
        if (a == b) return;
        if (size[a] < size[b]) {
            int swap = a;
            a = b;
            b = swap;
        }
        parent[b] = a;
        size[a] += size[b];
        size[b] = 0;
    }

    int sizeOf(int index) {
        return size[find(index)];
    }

    int[] componentSizes() {
        return Arrays.stream(size).filter(n -> n > 0).sorted().toArray();
    }

    static void printSizes(int[] sizes, boolean descending) {
        StringJoiner output = new StringJoiner(" ");
        for (int i = 0; i < sizes.length; i++) {
            int size = sizes[descending ? sizes.length - 1 - i : i];
            if (size > 0) output.add(Integer.toString(size));
        }
        System.out.println(output);
    }
}
