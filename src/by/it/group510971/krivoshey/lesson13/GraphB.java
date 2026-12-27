package by.it.group510971.krivoshey.lesson13;

import java.util.HashSet;
import java.util.Map;
import java.util.Scanner;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

//поиск циклов в орграфе обходом в глубину
public class GraphB {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.println(hasCycle(readGraph(scanner.nextLine())) ? "yes" : "no");
    }

    //разбирает строку вида "1 -> 2, 1 -> 3"
    static Map<String, TreeSet<String>> readGraph(String line) {
        Map<String, TreeSet<String>> graph = new TreeMap<>();
        for (String edge : line.split(",")) {
            String[] vertices = edge.split("->");
            String from = vertices[0].trim();
            String to = vertices[1].trim();
            graph.computeIfAbsent(from, key -> new TreeSet<>()).add(to);
            graph.computeIfAbsent(to, key -> new TreeSet<>());
        }
        return graph;
    }

    static boolean hasCycle(Map<String, TreeSet<String>> graph) {
        Set<String> onPath = new HashSet<>();       //вершины текущего пути
        Set<String> finished = new HashSet<>();     //вершины, из которых цикл точно недостижим
        for (String vertex : graph.keySet()) {
            if (findCycle(graph, vertex, onPath, finished)) {
                return true;
            }
        }
        return false;
    }

    private static boolean findCycle(Map<String, TreeSet<String>> graph, String vertex,
                                     Set<String> onPath, Set<String> finished) {
        if (finished.contains(vertex)) {
            return false;
        }
        if (!onPath.add(vertex)) {
            return true;            //вернулись в вершину текущего пути, значит это цикл
        }
        for (String next : graph.get(vertex)) {
            if (findCycle(graph, next, onPath, finished)) {
                return true;
            }
        }
        onPath.remove(vertex);
        finished.add(vertex);
        return false;
    }
}
