package by.it.group510971.m_dunay.lesson13;

import java.util.*;

public class GraphA {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        String line = sc.nextLine();

        Map<String, List<String>> graph = new HashMap<>();
        Map<String, Integer> indegree = new HashMap<>();

        String[] parts = line.split(",");
        for (String part : parts) {
            String[] pair = part.split("->");
            String from = pair[0].trim();
            String to = pair[1].trim();

            graph.computeIfAbsent(from, k -> new ArrayList<>()).add(to);
            graph.computeIfAbsent(to, k -> new ArrayList<>());
            indegree.putIfAbsent(from, 0);
            indegree.putIfAbsent(to, 0);
            indegree.put(to, indegree.get(to) + 1);
        }

        // PriorityQueue даёт лексикографически наименьшую вершину на каждом шаге
        PriorityQueue<String> queue = new PriorityQueue<>();
        for (String v : indegree.keySet()) {
            if (indegree.get(v) == 0) {
                queue.add(v);
            }
        }

        List<String> result = new ArrayList<>();
        while (!queue.isEmpty()) {
            String v = queue.poll();
            result.add(v);
            for (String to : graph.get(v)) {
                int d = indegree.get(to) - 1;
                indegree.put(to, d);
                if (d == 0) {
                    queue.add(to);
                }
            }
        }

        for (int i = 0; i < result.size(); i++) {
            if (i > 0) System.out.print(" ");
            System.out.print(result.get(i));
        }
        System.out.println();
    }
}