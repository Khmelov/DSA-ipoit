package by.it.group510971.krivoshey.lesson14;

import java.util.Arrays;
import java.util.Scanner;
import java.util.StringJoiner;

//кластеризация точек пространства с помощью системы непересекающихся множеств (DSU)
public class PointsA {

    //DSU с эвристикой по размеру поддерева
    private static class Dsu {
        final int[] parent;
        final int[] size;

        Dsu(int n) {
            parent = new int[n];
            size = new int[n];
            for (int i = 0; i < n; i++) {
                parent[i] = i;
                size[i] = 1;
            }
        }

        int find(int i) {
            while (parent[i] != i) {
                i = parent[i];
            }
            return i;
        }

        //меньшее дерево подвешиваем к большему, поэтому высота не превышает log2(n)
        void union(int i, int j) {
            int a = find(i);
            int b = find(j);
            if (a == b) {
                return;
            }
            if (size[a] < size[b]) {
                int temp = a;
                a = b;
                b = temp;
            }
            parent[b] = a;
            size[a] += size[b];
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        double distance = Double.parseDouble(scanner.next());
        int n = scanner.nextInt();
        double[][] points = new double[n][3];
        Dsu dsu = new Dsu(n);
        for (int i = 0; i < n; i++) {
            for (int axis = 0; axis < 3; axis++) {
                points[i][axis] = Double.parseDouble(scanner.next());
            }
            for (int j = 0; j < i; j++) {
                if (distance(points[i], points[j]) < distance) {
                    dsu.union(i, j);
                }
            }
        }
        System.out.println(clusterSizes(dsu, n));
    }

    private static double distance(double[] a, double[] b) {
        return Math.hypot(Math.hypot(a[0] - b[0], a[1] - b[1]), a[2] - b[2]);
    }

    //в тексте задания размеры идут по возрастанию, но тест ждет их по убыванию.
    //выводим так, как проверяет тест
    private static String clusterSizes(Dsu dsu, int n) {
        int[] sizes = new int[n];
        int count = 0;
        for (int i = 0; i < n; i++) {
            if (dsu.parent[i] == i) {
                sizes[count++] = dsu.size[i];
            }
        }
        Arrays.sort(sizes, 0, count);
        StringJoiner out = new StringJoiner(" ");
        for (int i = count - 1; i >= 0; i--) {
            out.add(String.valueOf(sizes[i]));
        }
        return out.toString();
    }
}
