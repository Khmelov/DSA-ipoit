package by.it.group510971.bruyevich.lesson14;

import java.util.*;

public class SitesB {
    private static int find(int[] p, int x) {
        if (p[x] != x) p[x] = find(p, p[x]);
        return p[x];
    }

    private static void union(int[] p, int[] size, int a, int b) {
        a = find(p, a);
        b = find(p, b);
        if (a == b) return;
        if (size[a] < size[b]) {
            int t = a;
            a = b;
            b = t;
        }
        p[b] = a;
        size[a] += size[b];
    }

    public static void main(String[] args) {
        Scanner in = new Scanner(System.in);
        Map<String, Integer> ids = new HashMap<>();
        List<String[]> edges = new ArrayList<>();
        while (in.hasNextLine()) {
            String line = in.nextLine().trim();
            if (line.equalsIgnoreCase("end")) break;
            if (line.isEmpty()) continue;
            String[] pair = line.split("\\s*\\+\\s*");
            if (pair.length != 2) continue;
            edges.add(pair);
            ids.computeIfAbsent(pair[0], k -> ids.size());
            ids.computeIfAbsent(pair[1], k -> ids.size());
        }
        int n = ids.size();
        int[] p = new int[n], size = new int[n];
        for (int i = 0; i < n; i++) {
            p[i] = i;
            size[i] = 1;
        }
        for (String[] e : edges) union(p, size, ids.get(e[0]), ids.get(e[1]));
        List<Integer> groups = new ArrayList<>();
        for (int i = 0; i < n; i++) if (find(p, i) == i) groups.add(size[i]);
        groups.sort(Comparator.reverseOrder());
        PointsA.print(groups);
    }
}
