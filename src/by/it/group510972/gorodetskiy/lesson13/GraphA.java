package by.it.group510972.gorodetskiy.lesson13;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Scanner;

public class GraphA {
    static Map<String, List<String>> readGraph() {
        Scanner scanner = new Scanner(System.in);
        Map<String, List<String>> graph = new HashMap<>();
        if (!scanner.hasNextLine()) return graph;
        for (String edge : scanner.nextLine().split(",")) {
            if (edge.isBlank()) continue;
            String[] vertices = edge.strip().split("\\s*->\\s*");
            graph.computeIfAbsent(vertices[0], k -> new ArrayList<>()).add(vertices[1]);
            graph.computeIfAbsent(vertices[1], k -> new ArrayList<>());
        }
        return graph;
    }

    static <T extends Comparable<? super T>> List<T> topologicalSort(Map<T, List<T>> graph) {
        Map<T, Integer> indegree = new HashMap<>();
        graph.keySet().forEach(v -> indegree.put(v, 0));
        graph.values().forEach(edges -> edges.forEach(v -> indegree.merge(v, 1, Integer::sum)));
        PriorityQueue<T> ready = new PriorityQueue<>();
        indegree.forEach((v, degree) -> {
            if (degree == 0) ready.add(v);
        });
        List<T> order = new ArrayList<>();
        while (!ready.isEmpty()) {
            T vertex = ready.remove();
            order.add(vertex);
            for (T next : graph.get(vertex)) {
                if (indegree.merge(next, -1, Integer::sum) == 0) ready.add(next);
            }
        }
        return order;
    }

    public static void main(String[] args) {
        System.out.println(String.join(" ", topologicalSort(readGraph())));
    }
}
