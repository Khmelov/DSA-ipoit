package by.it.group510971.bruyevich.lesson13;

import java.util.*;

public class GraphB {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        String input = scanner.hasNextLine() ? scanner.nextLine() : "";
        Map<String, List<String>> graph = new HashMap<>();
        for (String edge : input.split(",")) {
            String[] pair = edge.trim().split("\\s*->\\s*");
            if (pair.length == 2) {
                graph.computeIfAbsent(pair[0].trim(), k -> new ArrayList<>()).add(pair[1].trim());
                graph.computeIfAbsent(pair[1].trim(), k -> new ArrayList<>());
            }
        }
        Map<String, Integer> state = new HashMap<>();
        boolean cycle = false;
        for (String v : graph.keySet())
            if (state.getOrDefault(v, 0) == 0 && dfs(v, graph, state)) {
                cycle = true;
                break;
            }
        System.out.println(cycle ? "yes" : "no");
    }

    private static boolean dfs(String v, Map<String, List<String>> graph, Map<String, Integer> state) {
        state.put(v, 1);
        for (String next : graph.get(v)) {
            int s = state.getOrDefault(next, 0);
            if (s == 1 || (s == 0 && dfs(next, graph, state))) return true;
        }
        state.put(v, 2);
        return false;
    }
}
