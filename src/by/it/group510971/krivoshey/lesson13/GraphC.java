package by.it.group510971.krivoshey.lesson13;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashSet;
import java.util.Map;
import java.util.Scanner;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

//компоненты сильной связности орграфа, алгоритм Косарайю
public class GraphC {

    //вершина -> вершины, в которые из нее ведут дуги
    private final TreeMap<String, TreeSet<String>> graph = new TreeMap<>();
    //тот же граф, в котором все дуги развернуты
    private final TreeMap<String, TreeSet<String>> reversed = new TreeMap<>();

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.print(new GraphC(scanner.nextLine()).getComponents());
    }

    //разбирает строку вида "C->B, C->I"
    GraphC(String line) {
        for (String edge : line.split(",")) {
            String[] vertices = edge.split("->");
            String from = vertices[0].trim();
            String to = vertices[1].trim();
            addEdge(graph, from, to);
            addEdge(reversed, to, from);
        }
    }

    private void addEdge(Map<String, TreeSet<String>> target, String from, String to) {
        target.computeIfAbsent(from, key -> new TreeSet<>()).add(to);
        target.computeIfAbsent(to, key -> new TreeSet<>());
    }

    String getComponents() {
        //1. обходим граф в глубину. Вершина попадает в стек, когда ее обход закончен,
        //поэтому наверху окажется вершина из компоненты-истока.
        //Начинаем с конца алфавита, чтобы независимые компоненты вышли по алфавиту
        Deque<String> finished = new ArrayDeque<>();
        Set<String> visited = new HashSet<>();
        for (String vertex : graph.descendingKeySet()) {
            visit(vertex, visited, finished);
        }
        //2. снимаем вершины со стека и обходим развернутый граф.
        //Все, что достижимо из вершины и еще не занято, и есть ее компонента
        StringBuilder out = new StringBuilder();
        visited.clear();
        while (!finished.isEmpty()) {
            TreeSet<String> component = new TreeSet<>();
            collect(finished.pop(), visited, component);
            if (!component.isEmpty()) {
                out.append(String.join("", component)).append('\n');
            }
        }
        return out.toString();
    }

    private void visit(String vertex, Set<String> visited, Deque<String> finished) {
        if (visited.add(vertex)) {
            for (String next : graph.get(vertex).descendingSet()) {
                visit(next, visited, finished);
            }
            finished.push(vertex);
        }
    }

    private void collect(String vertex, Set<String> visited, Set<String> component) {
        if (visited.add(vertex)) {
            component.add(vertex);
            for (String next : reversed.get(vertex)) {
                collect(next, visited, component);
            }
        }
    }
}
