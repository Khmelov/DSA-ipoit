package by.it.group510971.stryhelski.lesson03;

import java.io.*;
import java.util.*;

public class A_Huffman {
    public static void main(String[] args) {
        var solver = new A_Huffman();
        var result = solver.encode(A_Huffman.class.getResourceAsStream("dataA.txt"));
        System.out.println(solver.codes.size() + " " + result.length());
        solver.codes.forEach((c, code) -> System.out.println(c + ": " + code));
        System.out.println(result);
    }

    String encode(InputStream stream) {
        Scanner in = new Scanner(stream);
        String text = in.next();
        Map<Character, Integer> counts = new TreeMap<>();
        for (char c : text.toCharArray()) counts.merge(c, 1, Integer::sum);
        PriorityQueue<Node> queue =
                new PriorityQueue<>(
                        Comparator.comparingInt(Node::weight).thenComparingInt(Node::order));
        int order = 0;
        for (var entry : counts.entrySet())
            queue.add(new Node(entry.getValue(), order++, entry.getKey(), null, null));
        while (queue.size() > 1) {
            Node left = queue.remove(), right = queue.remove();
            queue.add(new Node(left.weight + right.weight, order++, ' ', left, right));
        }
        codes.clear();
        fill(queue.remove(), "");
        StringBuilder bits = new StringBuilder();
        for (char c : text.toCharArray()) bits.append(codes.get(c));
        return bits.toString();
    }

    private record Node(int weight, int order, char symbol, Node left, Node right) {}

    private final Map<Character, String> codes = new TreeMap<>();

    private void fill(Node node, String code) {
        if (node.left == null) codes.put(node.symbol, code.isEmpty() ? "0" : code);
        else {
            fill(node.left, code + "0");
            fill(node.right, code + "1");
        }
    }
}
