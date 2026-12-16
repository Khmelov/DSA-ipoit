package by.it.group510971.stryhelski.lesson13;

import java.util.*;

public class GraphA {

    static Map<String, Set<String>> read() {
        Map<String, Set<String>> graph = new TreeMap<>();
        Scanner in = new Scanner(System.in);
        if (!in.hasNextLine()) return graph;
        for (String edge : in.nextLine().split(",")) {
            if (edge.isBlank()) continue;
            String[] pair = edge.trim().split("\\s*->\\s*");
            graph.computeIfAbsent(pair[0], k -> new TreeSet<>()).add(pair[1]);
            graph.computeIfAbsent(pair[1], k -> new TreeSet<>());
        }
        return graph;
    }

    static List<String> order(Map<String, Set<String>> graph) {
        Map<String, Integer> degree = new HashMap<>();
        for (String vertex : graph.keySet()) degree.put(vertex, 0);
        for (var edges : graph.values()) for (String to : edges) degree.merge(to, 1, Integer::sum);
        PriorityQueue<String> ready = new PriorityQueue<>();
        degree.forEach(
                (v, d) -> {
                    if (d == 0) ready.add(v);
                });
        List<String> result = new ArrayList<>();
        while (!ready.isEmpty()) {
            String v = ready.remove();
            result.add(v);
            for (String to : graph.get(v))
                if (degree.merge(to, -1, Integer::sum) == 0) ready.add(to);
        }
        return result;
    }

    public static void main(String[] args) {
        System.out.println(String.join(" ", order(read())));
    }
}
