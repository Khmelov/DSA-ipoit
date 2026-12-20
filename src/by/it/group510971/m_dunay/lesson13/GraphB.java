package by.it.group510971.m_dunay.lesson13;

import java.util.*;

public class GraphB {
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

        Queue<String> queue = new LinkedList<>();
        for (String v : indegree.keySet()) {
            if (indegree.get(v) == 0) {
                queue.add(v);
            }
        }

        int visited = 0;
        while (!queue.isEmpty()) {
            String v = queue.poll();
            visited++;
            for (String to : graph.get(v)) {
                int d = indegree.get(to) - 1;
                indegree.put(to, d);
                if (d == 0) {
                    queue.add(to);
                }
            }
        }

        if (visited < indegree.size()) {
            System.out.println("yes");
        } else {
            System.out.println("no");
        }
    }
}