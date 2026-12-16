package by.it.group510971.stryhelski.lesson14;

import java.util.*;

public class StatesHanoiTowerC {

    private final int[] height, first;
    private final DisjointSets groups;
    private int step;

    private StatesHanoiTowerC(int n) {
        height = new int[] {n, 0, 0};
        first = new int[n + 1];
        Arrays.fill(first, -1);
        groups = new DisjointSets((1 << n) - 1);
    }

    private void move(int n, int from, int to, int spare) {
        if (n == 0) return;
        move(n - 1, from, spare, to);
        height[from]--;
        height[to]++;
        int max = Math.max(height[0], Math.max(height[1], height[2]));
        if (first[max] < 0) first[max] = step;
        else groups.union(first[max], step);
        step++;
        move(n - 1, spare, to, from);
    }

    public static void main(String[] args) {
        int n = new Scanner(System.in).nextInt();
        StatesHanoiTowerC tower = new StatesHanoiTowerC(n);
        tower.move(n, 0, 1, 2);
        tower.groups.printSizes(true);
    }
}
