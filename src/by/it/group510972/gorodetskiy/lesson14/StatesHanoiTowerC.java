package by.it.group510972.gorodetskiy.lesson14;

import java.util.Arrays;
import java.util.Scanner;

public class StatesHanoiTowerC {
    private final DisjointSets states;
    private final int[] representative;
    private final int[] heights;
    private int step;

    private StatesHanoiTowerC(int disks) {
        states = new DisjointSets((1 << disks) - 1);
        representative = new int[disks + 1];
        Arrays.fill(representative, -1);
        heights = new int[]{disks, 0, 0};
    }

    private void move(int disks, int from, int to, int spare) {
        if (disks == 0) return;
        move(disks - 1, from, spare, to);
        heights[from]--;
        heights[to]++;
        int maximum = Math.max(heights[0], Math.max(heights[1], heights[2]));
        if (representative[maximum] < 0) representative[maximum] = step;
        else states.union(representative[maximum], step);
        step++;
        move(disks - 1, spare, to, from);
    }

    public static void main(String[] args) {
        int disks = new Scanner(System.in).nextInt();
        if (disks < 0 || disks >= 31) throw new IllegalArgumentException("Число дисков вне допустимого диапазона");
        StatesHanoiTowerC tower = new StatesHanoiTowerC(disks);
        tower.move(disks, 0, 1, 2);
        int[] sizes = new int[disks + 1];
        for (int i = 1; i <= disks; i++) {
            if (tower.representative[i] >= 0) sizes[i] = tower.states.sizeOf(tower.representative[i]);
        }
        Arrays.sort(sizes);
        DisjointSets.printSizes(sizes, false);
    }
}
