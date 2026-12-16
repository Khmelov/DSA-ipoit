package by.it.group510971.stryhelski.lesson02;

import java.io.*;
import java.util.*;

public class C_GreedyKnapsack {
    public static void main(String[] args) {
        var solver = new C_GreedyKnapsack();
        var result = solver.calc(C_GreedyKnapsack.class.getResourceAsStream("greedyKnapsack.txt"));
        System.out.println(result);
    }

    double calc(InputStream stream) {
        Scanner in = new Scanner(stream);
        int n = in.nextInt(), capacity = in.nextInt();
        record Item(int cost, int weight) {}
        Item[] items = new Item[n];
        for (int i = 0; i < n; i++) items[i] = new Item(in.nextInt(), in.nextInt());
        Arrays.sort(
                items, (a, b) -> Long.compare((long) b.cost * a.weight, (long) a.cost * b.weight));
        double total = 0;
        for (Item item : items) {
            int take = Math.min(capacity, item.weight);
            total += (double) take * item.cost / item.weight;
            capacity -= take;
            if (capacity == 0) break;
        }
        return total;
    }
}
