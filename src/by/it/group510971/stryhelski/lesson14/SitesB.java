package by.it.group510971.stryhelski.lesson14;

import java.util.*;

public class SitesB {
    public static void main(String[] args) {
        Map<String, Integer> ids = new HashMap<>();
        List<int[]> links = new ArrayList<>();
        Scanner in = new Scanner(System.in);
        while (in.hasNextLine()) {
            String line = in.nextLine().trim();
            if (line.equals("end")) break;
            int split = line.indexOf('+');
            int a = ids.computeIfAbsent(line.substring(0, split), k -> ids.size());
            int b = ids.computeIfAbsent(line.substring(split + 1), k -> ids.size());
            links.add(new int[] {a, b});
        }
        DisjointSets groups = new DisjointSets(ids.size());
        for (int[] edge : links) groups.union(edge[0], edge[1]);
        groups.printSizes(false);
    }
}
