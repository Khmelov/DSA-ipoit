package by.it.group510972.gorodetskiy.lesson13;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class GraphC {
    private record Frame(String vertex, Iterator<String> edges) {}

    public static void main(String[] args) {
        var graph = GraphA.readGraph();
        Map<String, List<String>> reversed = new HashMap<>();
        graph.keySet().forEach(v -> reversed.put(v, new ArrayList<>()));
        graph.forEach((from, edges) -> edges.forEach(to -> reversed.get(to).add(from)));

        List<String> finished = new ArrayList<>();
        Set<String> visited = new HashSet<>();
        ArrayDeque<Frame> dfs = new ArrayDeque<>();
        for (String start : graph.keySet()) {
            if (!visited.add(start)) continue;
            dfs.push(new Frame(start, graph.get(start).iterator()));
            while (!dfs.isEmpty()) {
                Frame frame = dfs.peek();
                if (!frame.edges.hasNext()) {
                    finished.add(dfs.pop().vertex);
                } else {
                    String next = frame.edges.next();
                    if (visited.add(next)) dfs.push(new Frame(next, graph.get(next).iterator()));
                }
            }
        }

        Collections.reverse(finished);
        Map<String, Integer> componentOf = new HashMap<>();
        List<String> labels = new ArrayList<>();
        ArrayDeque<String> pending = new ArrayDeque<>();
        for (String start : finished) {
            if (componentOf.containsKey(start)) continue;
            int component = labels.size();
            List<String> members = new ArrayList<>();
            componentOf.put(start, component);
            pending.push(start);
            while (!pending.isEmpty()) {
                String vertex = pending.pop();
                members.add(vertex);
                for (String next : reversed.get(vertex)) {
                    if (componentOf.putIfAbsent(next, component) == null) pending.push(next);
                }
            }
            Collections.sort(members);
            labels.add(String.join("", members));
        }

        record Component(String label, int id) implements Comparable<Component> {
            @Override
            public int compareTo(Component other) {
                int order = label.compareTo(other.label);
                return order != 0 ? order : Integer.compare(id, other.id);
            }
        }
        List<Component> components = new ArrayList<>();
        Map<Component, List<Component>> condensed = new HashMap<>();
        for (String label : labels) {
            Component component = new Component(label, components.size());
            components.add(component);
            condensed.put(component, new ArrayList<>());
        }
        graph.forEach((from, edges) -> {
            Component source = components.get(componentOf.get(from));
            for (String to : edges) {
                Component target = components.get(componentOf.get(to));
                if (source != target) condensed.get(source).add(target);
            }
        });
        for (Component component : GraphA.topologicalSort(condensed)) {
            System.out.println(component.label());
        }
    }
}
