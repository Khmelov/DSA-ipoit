package by.it.group510972.gorodetskiy.lesson14;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class SitesB {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        Map<String, Integer> sites = new HashMap<>();
        List<int[]> links = new ArrayList<>();
        while (scanner.hasNext()) {
            String pair = scanner.next();
            if (pair.equals("end")) break;
            int plus = pair.indexOf('+');
            int a = sites.computeIfAbsent(pair.substring(0, plus), k -> sites.size());
            int b = sites.computeIfAbsent(pair.substring(plus + 1), k -> sites.size());
            links.add(new int[]{a, b});
        }
        DisjointSets clusters = new DisjointSets(sites.size());
        for (int[] link : links) clusters.union(link[0], link[1]);
        DisjointSets.printSizes(clusters.componentSizes(), true);
    }
}
