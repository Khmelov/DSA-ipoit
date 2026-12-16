package by.it.group510971.petuk.lesson13;

import java.util.*;

public class GraphC {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        String line = scanner.nextLine().trim();

        List<String[]> edges = new ArrayList<>();
        TreeSet<String> vertices = new TreeSet<>();
        if (!line.isEmpty()) {
            for (String part : line.split(",")) {
                part = part.trim();
                if (part.isEmpty()) continue;
                String[] ab = part.split("->");
                String from = ab[0].trim();
                String to = ab[1].trim();
                edges.add(new String[]{from, to});
                vertices.add(from);
                vertices.add(to);
            }
        }

        Map<String, List<String>> adj = new HashMap<>();
        Map<String, List<String>> radj = new HashMap<>();
        for (String v : vertices) {
            adj.put(v, new ArrayList<>());
            radj.put(v, new ArrayList<>());
        }
        for (String[] e : edges) {
            adj.get(e[0]).add(e[1]);
            radj.get(e[1]).add(e[0]);
        }

        Set<String> visited = new HashSet<>();
        List<String> order = new ArrayList<>();
        for (String v : vertices) {
            if (!visited.contains(v)) dfs1(v, adj, visited, order);
        }

        visited.clear();
        List<List<String>> components = new ArrayList<>();
        for (int i = order.size() - 1; i >= 0; i--) {
            String v = order.get(i);
            if (!visited.contains(v)) {
                List<String> comp = new ArrayList<>();
                dfs2(v, radj, visited, comp);
                Collections.sort(comp);
                components.add(comp);
            }
        }

        StringBuilder sb = new StringBuilder();
        for (List<String> comp : components) {
            for (String v : comp) sb.append(v);
            sb.append("\n");
        }
        System.out.print(sb.toString());
    }

    private static void dfs1(String v, Map<String, List<String>> adj, Set<String> visited, List<String> order) {
        visited.add(v);
        for (String to : adj.get(v)) {
            if (!visited.contains(to)) dfs1(to, adj, visited, order);
        }
        order.add(v);
    }

    private static void dfs2(String v, Map<String, List<String>> radj, Set<String> visited, List<String> comp) {
        visited.add(v);
        comp.add(v);
        for (String to : radj.get(v)) {
            if (!visited.contains(to)) dfs2(to, radj, visited, comp);
        }
    }
}