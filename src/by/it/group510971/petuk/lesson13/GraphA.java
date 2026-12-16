package by.it.group510971.petuk.lesson13;

import java.util.*;

public class GraphA {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        String line = scanner.nextLine().trim();

        List<char[]> edges = new ArrayList<>();
        TreeSet<Character> vertices = new TreeSet<>();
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
        Map<Character, Integer> inDegree = new HashMap<>();
        for (char v : vertices) {
            adj.put(v, new ArrayList<>());
            inDegree.put(v, 0);
        }
        for (char[] e : edges) {
            adj.get(e[0]).add(e[1]);
            inDegree.put(e[1], inDegree.get(e[1]) + 1);
        }

        TreeSet<Character> queue = new TreeSet<>();
        for (char v : vertices) {
            if (inDegree.get(v) == 0) queue.add(v);
        }

        StringBuilder sb = new StringBuilder();
        while (!queue.isEmpty()) {
            char v = queue.pollFirst();
            sb.append(v).append(" ");
            for (char to : adj.get(v)) {
                int d = inDegree.get(to) - 1;
                inDegree.put(to, d);
                if (d == 0) queue.add(to);
            }
        }

        System.out.println(sb.toString().trim());
    }
}