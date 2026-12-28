package by.it.group510971.krivoshey.lesson13;

import java.util.Map;
import java.util.Scanner;
import java.util.StringJoiner;
import java.util.TreeMap;
import java.util.TreeSet;

//топологическая сортировка орграфа алгоритмом Кана
public class GraphA {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.println(topologicalSort(readGraph(scanner.nextLine())));
    }

    //разбирает строку вида "0 -> 2, 1 -> 3": вершина -> вершины, в которые из нее ведут дуги.
    //повторы дуг множество отбрасывает само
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

    static String topologicalSort(Map<String, TreeSet<String>> graph) {
        Map<String, Integer> incoming = new TreeMap<>();    //сколько дуг входит в вершину
        for (String vertex : graph.keySet()) {
            incoming.putIfAbsent(vertex, 0);
            for (String next : graph.get(vertex)) {
                incoming.merge(next, 1, Integer::sum);
            }
        }
        //вершины без входящих дуг. TreeSet выдает их по алфавиту
        TreeSet<String> ready = new TreeSet<>();
        for (String vertex : graph.keySet()) {
            if (incoming.get(vertex) == 0) {
                ready.add(vertex);
            }
        }
        StringJoiner out = new StringJoiner(" ");
        while (!ready.isEmpty()) {
            String vertex = ready.pollFirst();
            out.add(vertex);
            //убираем вершину из графа вместе с ее исходящими дугами
            for (String next : graph.get(vertex)) {
                if (incoming.merge(next, -1, Integer::sum) == 0) {
                    ready.add(next);
                }
            }
        }
        return out.toString();
    }
}
