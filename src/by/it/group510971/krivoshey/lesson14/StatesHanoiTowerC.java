package by.it.group510971.krivoshey.lesson14;

import java.util.Scanner;

//группировка состояний Ханойских башен по наибольшей высоте с помощью DSU, без коллекций
public class StatesHanoiTowerC {

    private final int[] height = new int[3];    //текущие высоты пирамид A, B, C
    private final int[] first;                  //first[h] - первый шаг с наибольшей высотой h или -1
    private int step = 0;

    //DSU: у каждого шага решения свой номер
    private final int[] parent;
    private final int[] size;

    private StatesHanoiTowerC(int n) {
        int steps = (1 << n) - 1;               //минимальное число ходов
        parent = new int[steps];
        size = new int[steps];
        first = new int[n + 1];
        for (int h = 0; h <= n; h++) {
            first[h] = -1;
        }
        height[0] = n;
        move(n, 0, 1, 2);
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.println(new StatesHanoiTowerC(scanner.nextInt()).getSizes());
    }

    //переносит n верхних колец со стержня from на стержень to
    private void move(int n, int from, int to, int free) {
        if (n == 0) {
            return;
        }
        move(n - 1, from, free, to);
        height[from]--;
        height[to]++;
        saveState();
        move(n - 1, free, to, from);
    }

    //добавляет новое состояние в DSU и объединяет с остальными состояниями той же высоты
    private void saveState() {
        int max = Math.max(height[0], Math.max(height[1], height[2]));
        parent[step] = step;
        size[step] = 1;
        if (first[max] < 0) {
            first[max] = step;
        } else {
            union(first[max], step);
        }
        step++;
    }

    private int find(int i) {
        int root = i;
        while (parent[root] != root) {
            root = parent[root];
        }
        while (parent[i] != root) {             //сокращение пути
            int next = parent[i];
            parent[i] = root;
            i = next;
        }
        return root;
    }

    private void union(int i, int j) {
        int a = find(i);
        int b = find(j);
        if (a == b) {
            return;
        }
        if (size[a] < size[b]) {                //меньшее поддерево подвешиваем к большему
            int temp = a;
            a = b;
            b = temp;
        }
        parent[b] = a;
        size[a] += size[b];
    }

    //размеры поддеревьев по возрастанию
    private String getSizes() {
        int[] sizes = new int[first.length];
        int count = 0;
        for (int start : first) {
            if (start >= 0) {
                //групп не больше n, поэтому хватает сортировки вставками
                int value = size[find(start)];
                int i = count++;
                while (i > 0 && sizes[i - 1] > value) {
                    sizes[i] = sizes[i - 1];
                    i--;
                }
                sizes[i] = value;
            }
        }
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < count; i++) {
            out.append(i == 0 ? "" : " ").append(sizes[i]);
        }
        return out.toString();
    }
}
