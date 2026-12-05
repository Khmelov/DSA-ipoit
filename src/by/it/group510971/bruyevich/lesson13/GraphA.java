package by.it.group510971.bruyevich.lesson13;

import java.util.*;

public class GraphA {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        String input = scanner.hasNextLine() ? scanner.nextLine() : "";
        Map<String, Set<String>> graph = new TreeMap<>();
        Map<String, Integer> indegree = new TreeMap<>();
        for (String edge : input.split(",")) {
            String[] pair = edge.trim().split("\\s*->\\s*");
            if (pair.length != 2) continue;
            String from = pair[0].trim(), to = pair[1].trim();
            graph.computeIfAbsent(from, k -> new TreeSet<>());
            graph.computeIfAbsent(to, k -> new TreeSet<>());
            indegree.putIfAbsent(from, 0);
            indegree.putIfAbsent(to, 0);
            if (graph.get(from).add(to)) indegree.put(to, indegree.get(to) + 1);
        }
        PriorityQueue<String> ready = new PriorityQueue<>();
        indegree.forEach((v, d) -> {
            if (d == 0) ready.add(v);
        });
        StringJoiner out = new StringJoiner(" ");
        while (!ready.isEmpty()) {
            String v = ready.remove();
            out.add(v);
            for (String next : graph.get(v)) {
                int d = indegree.merge(next, -1, Integer::sum);
                if (d == 0) ready.add(next);
            }
        }
        System.out.println(out);
    }
}
