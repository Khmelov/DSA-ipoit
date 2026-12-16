package by.it.group510971.petuk.lesson13;

import java.util.*;

public class GraphB {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        String line = scanner.nextLine().trim();

        List<char[]> edges = new ArrayList<>();
        Set<Character> vertices = new HashSet<>();
        if (!line.isEmpty()) {
            for (String part : line.split(",")) {
                part = part.trim();
                if (part.isEmpty()) continue;
                String[] ab = part.split("->");
                char from = ab[0].trim().charAt(0);
                char to = ab[1].trim().charAt(0);
                edges.add(new char[]{from, to});
                vertices.add(from);
                vertices.add(to);
            }
        }

        Map<Character, List<Character>> adj = new HashMap<>();
        for (char v : vertices) adj.put(v, new ArrayList<>());
        for (char[] e : edges) adj.get(e[0]).add(e[1]);

        Map<Character, Integer> color = new HashMap<>();
        for (char v : vertices) color.put(v, 0);

        boolean hasCycle = false;
        for (char v : vertices) {
            if (color.get(v) == 0 && dfs(v, adj, color)) {
                hasCycle = true;
                break;
            }
        }

        System.out.println(hasCycle ? "yes" : "no");
    }

    private static boolean dfs(char v, Map<Character, List<Character>> adj, Map<Character, Integer> color) {
        color.put(v, 1);
        for (char to : adj.get(v)) {
            if (color.get(to) == 1) return true;
            if (color.get(to) == 0 && dfs(to, adj, color)) return true;
        }
        color.put(v, 2);
        return false;
    }
}