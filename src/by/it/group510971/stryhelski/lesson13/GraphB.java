package by.it.group510971.stryhelski.lesson13;

import java.util.*;

public class GraphB {
    public static void main(String[] args) {
        var graph = GraphA.read();
        System.out.println(GraphA.order(graph).size() == graph.size() ? "no" : "yes");
    }
}
