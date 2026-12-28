package by.it.group510972.gorodetskiy.lesson13;

public class GraphB {
    public static void main(String[] args) {
        var graph = GraphA.readGraph();
        System.out.println(GraphA.topologicalSort(graph).size() == graph.size() ? "no" : "yes");
    }
}
