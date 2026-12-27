package by.it.group510971.bezruchko.lesson13;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Scanner;
import java.util.Set;
import java.util.TreeSet;

public class GraphC {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        if (!scanner.hasNextLine()) {
            return;
        }

        String line = scanner.nextLine();

        Map<String, List<String>> graph = new HashMap<>();
        Map<String, List<String>> reverseGraph = new HashMap<>();
        Set<String> vertices = new TreeSet<>();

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

                vertices.add(from);
                vertices.add(to);

                graph.computeIfAbsent(from, k -> new ArrayList<>()).add(to);
                reverseGraph.computeIfAbsent(to, k -> new ArrayList<>()).add(from);
            }
        }

        // Сортируем списки смежности лексикографически
        for (List<String> list : graph.values()) {
            list.sort(String::compareTo);
        }
        for (List<String> list : reverseGraph.values()) {
            list.sort(String::compareTo);
        }

        // Первый проход алгоритма Косараджу
        Set<String> visited = new HashSet<>();
        List<String> order = new ArrayList<>();

        for (String vertex : vertices) {
            if (!visited.contains(vertex)) {
                dfs1(vertex, graph, visited, order);
            }
        }

        // Второй проход на обратном графе
        Map<String, Integer> componentIndex = new HashMap<>();
        List<List<String>> components = new ArrayList<>();
        visited.clear();

        for (int i = order.size() - 1; i >= 0; i--) {
            String vertex = order.get(i);

            if (!visited.contains(vertex)) {
                List<String> component = new ArrayList<>();
                dfs2(vertex, reverseGraph, visited, component);

                component.sort(String::compareTo);

                int index = components.size();
                for (String v : component) {
                    componentIndex.put(v, index);
                }

                components.add(component);
            }
        }

        // Строим граф компонент (конденсацию)
        int componentCount = components.size();
        List<Set<Integer>> componentGraph = new ArrayList<>();
        for (int i = 0; i < componentCount; i++) {
            componentGraph.add(new HashSet<>());
        }

        int[] indegree = new int[componentCount];

        for (String from : vertices) {
            int fromComponent = componentIndex.get(from);

            List<String> neighbours = graph.get(from);
            if (neighbours == null) {
                continue;
            }

            for (String to : neighbours) {
                int toComponent = componentIndex.get(to);

                if (fromComponent != toComponent
                        && componentGraph.get(fromComponent).add(toComponent)) {
                    indegree[toComponent]++;
                }
            }
        }

        // Топологическая сортировка компонент: истоки идут первыми, стоки — последними
        PriorityQueue<Integer> queue = new PriorityQueue<>(
                Comparator.comparing(index -> components.get(index).get(0))
        );

        for (int i = 0; i < componentCount; i++) {
            if (indegree[i] == 0) {
                queue.add(i);
            }
        }

        StringBuilder result = new StringBuilder();

        while (!queue.isEmpty()) {
            int component = queue.poll();

            List<String> verticesOfComponent = components.get(component);
            for (String vertex : verticesOfComponent) {
                result.append(vertex);
            }
            result.append('\n');

            for (int next : componentGraph.get(component)) {
                indegree[next]--;
                if (indegree[next] == 0) {
                    queue.add(next);
                }
            }
        }

        System.out.print(result);
    }

    private static void dfs1(String vertex,
                             Map<String, List<String>> graph,
                             Set<String> visited,
                             List<String> order) {
        visited.add(vertex);

        List<String> neighbours = graph.get(vertex);
        if (neighbours != null) {
            for (String neighbour : neighbours) {
                if (!visited.contains(neighbour)) {
                    dfs1(neighbour, graph, visited, order);
                }
            }
        }

        order.add(vertex);
    }

    private static void dfs2(String vertex,
                             Map<String, List<String>> reverseGraph,
                             Set<String> visited,
                             List<String> component) {
        visited.add(vertex);
        component.add(vertex);

        List<String> neighbours = reverseGraph.get(vertex);
        if (neighbours != null) {
            for (String neighbour : neighbours) {
                if (!visited.contains(neighbour)) {
                    dfs2(neighbour, reverseGraph, visited, component);
                }
            }
        }
    }

}