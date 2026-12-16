package by.it.group510971.stryhelski.lesson13;

import java.util.*;

public class GraphC {

    // Обход с записью вершины при выходе.
    private static void visit(
            String start, Map<String, Set<String>> graph, Set<String> seen, Deque<String> order) {
        record Frame(String vertex, Iterator<String> edges) {}
        Deque<Frame> stack = new ArrayDeque<>();
        seen.add(start);
        stack.push(new Frame(start, graph.get(start).iterator()));
        while (!stack.isEmpty()) {
            Frame f = stack.peek();
            if (!f.edges.hasNext()) {
                order.push(stack.pop().vertex);
                continue;
            }
            String v = f.edges.next();
            if (seen.add(v)) stack.push(new Frame(v, graph.get(v).iterator()));
        }
    }

    public static void main(String[] args) {
        var graph = GraphA.read();
        Map<String, Set<String>> reverse = new HashMap<>();
        for (String v : graph.keySet()) reverse.put(v, new TreeSet<>());
        graph.forEach((v, edges) -> edges.forEach(to -> reverse.get(to).add(v)));
        Deque<String> order = new ArrayDeque<>();
        Set<String> seen = new HashSet<>();
        for (String v : graph.keySet()) if (!seen.contains(v)) visit(v, graph, seen, order);
        seen.clear();
        for (String v : order)
            if (!seen.contains(v)) {
                Deque<String> component = new ArrayDeque<>();
                visit(v, reverse, seen, component);
                System.out.println(String.join("", new TreeSet<>(component)));
            }
    }
}
