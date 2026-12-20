package by.it.group510971.m_dunay.lesson13;

import java.util.*;

public class GraphC {
    static Map<String, List<String>> graph = new HashMap<>();
    static Map<String, List<String>> reverse = new HashMap<>();
    static Set<String> visited = new HashSet<>();
    static List<String> order = new ArrayList<>();

    static void dfs1(String v) {
        visited.add(v);
        for (String to : graph.get(v)) {
            if (!visited.contains(to)) dfs1(to);
        }
        order.add(v);
    }

    static void dfs2(String v, List<String> comp) {
        visited.add(v);
        comp.add(v);
        for (String to : reverse.get(v)) {
            if (!visited.contains(to)) dfs2(to, comp);
        }
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        String line = sc.nextLine();

        Set<String> allVertices = new TreeSet<>();
        String[] parts = line.split(",");
        for (String part : parts) {
            String[] pair = part.split("->");
            String from = pair[0].trim();
            String to = pair[1].trim();

            graph.computeIfAbsent(from, k -> new ArrayList<>()).add(to);
            graph.computeIfAbsent(to, k -> new ArrayList<>());
            reverse.computeIfAbsent(to, k -> new ArrayList<>()).add(from);
            reverse.computeIfAbsent(from, k -> new ArrayList<>());
            allVertices.add(from);
            allVertices.add(to);
        }

        // первый проход: порядок завершения
        for (String v : allVertices) {
            if (!visited.contains(v)) dfs1(v);
        }
        Collections.reverse(order);

        // второй проход по транспонированному графу
        visited.clear();
        for (String v : order) {
            if (!visited.contains(v)) {
                List<String> comp = new ArrayList<>();
                dfs2(v, comp);
                Collections.sort(comp);
                StringBuilder sb = new StringBuilder();
                for (String s : comp) sb.append(s);
                System.out.println(sb.toString());
            }
        }
    }
}