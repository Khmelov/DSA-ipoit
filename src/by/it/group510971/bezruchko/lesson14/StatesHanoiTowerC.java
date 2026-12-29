package by.it.group510971.bezruchko.lesson14; // при необходимости замените номер урока

import java.util.Scanner;

public class StatesHanoiTowerC {

    // DSU с двумя эвристиками:
    // 1) объединение по размеру поддерева
    // 2) сжатие путей при поиске
    private static class DSU {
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
            int root = x;
            while (parent[root] != root) {
                root = parent[root];
            }

            // сжатие пути
            while (parent[x] != x) {
                int next = parent[x];
                parent[x] = root;
                x = next;
            }

            return root;
        }

        void union(int a, int b) {
            a = find(a);
            b = find(b);

            if (a == b) {
                return;
            }

            // объединение по размеру: меньшее подвешиваем к большему
            if (size[a] < size[b]) {
                int tmp = a;
                a = b;
                b = tmp;
            }

            parent[b] = a;
            size[a] += size[b];
        }
    }

    private static DSU dsu;
    private static int[] firstStepForHeight;
    private static final int[] heights = new int[3]; // 0 = A, 1 = B, 2 = C
    private static int stepIndex;
    private static int N;

    private static void hanoi(int n, int from, int to, int aux) {
        if (n == 0) {
            return;
        }

        hanoi(n - 1, from, aux, to);

        // Переносим диск n со стержня from на стержень to
        heights[from]--;
        heights[to]++;

        int maxHeight = heights[0];
        if (heights[1] > maxHeight) {
            maxHeight = heights[1];
        }
        if (heights[2] > maxHeight) {
            maxHeight = heights[2];
        }

        if (firstStepForHeight[maxHeight] == -1) {
            firstStepForHeight[maxHeight] = stepIndex;
        } else {
            dsu.union(stepIndex, firstStepForHeight[maxHeight]);
        }

        stepIndex++;

        hanoi(n - 1, aux, to, from);
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        N = scanner.nextInt();

        int moves = (int) ((1L << N) - 1);

        dsu = new DSU(moves);
        firstStepForHeight = new int[N + 1];

        for (int i = 0; i <= N; i++) {
            firstStepForHeight[i] = -1;
        }

        // Стартовое состояние: пирамида A высоты N, B и C пустые
        heights[0] = N;
        heights[1] = 0;
        heights[2] = 0;

        stepIndex = 0;

        // Переносим пирамиду с A на B, используя C как вспомогательный
        hanoi(N, 0, 1, 2);

        // Размеры компонент (групп с одинаковой максимальной высотой)
        int[] componentSizes = new int[N + 1];
        int componentCount = 0;

        for (int h = 0; h <= N; h++) {
            if (firstStepForHeight[h] != -1) {
                int root = dsu.find(firstStepForHeight[h]);
                componentSizes[componentCount++] = dsu.size[root];
            }
        }

        // Сортировка вставками по возрастанию (без коллекций)
        for (int i = 1; i < componentCount; i++) {
            int key = componentSizes[i];
            int j = i - 1;

            while (j >= 0 && componentSizes[j] > key) {
                componentSizes[j + 1] = componentSizes[j];
                j--;
            }

            componentSizes[j + 1] = key;
        }

        for (int i = 0; i < componentCount; i++) {
            if (i > 0) {
                System.out.print(" ");
            }
            System.out.print(componentSizes[i]);
        }
        System.out.println();
    }
}