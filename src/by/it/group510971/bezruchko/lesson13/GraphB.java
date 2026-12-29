package by.it.group510971.bezruchko.lesson13;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class GraphB {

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

        // Алгоритм Кана: если удалось обработать все вершины — цикла нет
        List<String> ready = new ArrayList<>();

        for (Map.Entry<String, Integer> entry : indegree.entrySet()) {
            if (entry.getValue() == 0) {
                ready.add(entry.getKey());
            }
        }

        int processed = 0;
        int totalVertices = indegree.size();

        while (!ready.isEmpty()) {
            String vertex = ready.remove(ready.size() - 1);
            processed++;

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

        // Если обработаны не все вершины — есть цикл
        System.out.println(processed == totalVertices ? "no" : "yes");
    }

}