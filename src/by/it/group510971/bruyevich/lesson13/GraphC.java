package by.it.group510971.bruyevich.lesson13;

import java.util.*;

public class GraphC {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        String input = scanner.hasNextLine() ? scanner.nextLine() : "";
        Map<String, Set<String>> graph = new TreeMap<>(), reverse = new TreeMap<>();
        for (String edge : input.split(",")) {
            String[] pair = edge.trim().split("\\s*->\\s*");
            if (pair.length == 2) {
                String a = pair[0].trim(), b = pair[1].trim();
                graph.computeIfAbsent(a, k -> new TreeSet<>()).add(b);
                graph.computeIfAbsent(b, k -> new TreeSet<>());
                reverse.computeIfAbsent(b, k -> new TreeSet<>()).add(a);
                reverse.computeIfAbsent(a, k -> new TreeSet<>());
            }
        }
        List<String> order = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        for (String v : graph.keySet()) finish(v, graph, seen, order);
        Collections.reverse(order);
        seen.clear();
        List<Set<String>> components = new ArrayList<>();
        Map<String, Integer> componentOf = new HashMap<>();
        for (String v : order)
            if (seen.add(v)) {
                Set<String> component = new TreeSet<>();
                collect(v, reverse, seen, component);
                int idx = components.size();
                components.add(component);
                for (String x : component) componentOf.put(x, idx);
            }
        List<Set<Integer>> dag = new ArrayList<>();
        int[] indegree = new int[components.size()];
        for (int i = 0; i < components.size(); i++) dag.add(new TreeSet<>());
        for (String v : graph.keySet())
            for (String w : graph.get(v)) {
                int a = componentOf.get(v), b = componentOf.get(w);
                if (a != b && dag.get(a).add(b)) indegree[b]++;
            }
        PriorityQueue<Integer> q = new PriorityQueue<>(Comparator.comparing(i -> components.get(i).iterator().next()));
        for (int i = 0; i < indegree.length; i++) if (indegree[i] == 0) q.add(i);
        StringBuilder out = new StringBuilder();
        while (!q.isEmpty()) {
            int i = q.remove();
            for (String v : components.get(i)) out.append(v);
            out.append('\n');
            for (int j : dag.get(i)) if (--indegree[j] == 0) q.add(j);
        }
        System.out.print(out);
    }

    private static void finish(String v, Map<String, Set<String>> g, Set<String> seen, List<String> order) {
        if (!seen.add(v)) return;
        for (String w : g.get(v)) finish(w, g, seen, order);
        order.add(v);
    }

    private static void collect(String v, Map<String, Set<String>> g, Set<String> seen, Set<String> c) {
        c.add(v);
        for (String w : g.get(v)) if (seen.add(w)) collect(w, g, seen, c);
    }
}
