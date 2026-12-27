package by.it.group510971.bezruchko.lesson13;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Scanner;

public class GraphA {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        if (!scanner.hasNextLine()) {
            return;
        }

        String line = scanner.nextLine();

        // indegree[v] — количество входящих рёбер в вершину v
        Map<String, Integer> indegree = new HashMap<>();

        // adjacency[u] — список вершин, в которые идут рёбра из u
        Map<String, List<String>> adjacency = new HashMap<>();

        if (!line.trim().isEmpty()) {
            String[] edges = line.split(",");

            for (String edge : edges) {
                edge = edge.trim();
                if (edge.isEmpty()) {
                    continue;
                }

                String[] parts = edge.split("->");
                String from = parts[0].trim();
                String to = parts[1].trim();

                // добавляем вершины в граф, если их ещё нет
                indegree.putIfAbsent(from, 0);
                indegree.putIfAbsent(to, 0);
                adjacency.putIfAbsent(from, new ArrayList<>());
                adjacency.putIfAbsent(to, new ArrayList<>());

                adjacency.get(from).add(to);
                indegree.put(to, indegree.get(to) + 1);
            }
        }

        // PriorityQueue даёт лексикографический порядок среди доступных вершин
        PriorityQueue<String> ready = new PriorityQueue<>();

        for (Map.Entry<String, Integer> entry : indegree.entrySet()) {
            if (entry.getValue() == 0) {
                ready.add(entry.getKey());
            }
        }

        StringBuilder result = new StringBuilder();
        boolean first = true;

        while (!ready.isEmpty()) {
            String vertex = ready.poll();

            if (!first) {
                result.append(" ");
            }
            result.append(vertex);
            first = false;

            List<String> neighbours = adjacency.get(vertex);
            if (neighbours != null) {
                for (String neighbour : neighbours) {
                    int newIndegree = indegree.get(neighbour) - 1;
                    indegree.put(neighbour, newIndegree);

                    if (newIndegree == 0) {
                        ready.add(neighbour);
                    }
                }
            }
        }

        System.out.println(result.toString());
    }

}