package by.it.group510971.zimatskij.lesson13;

import java.io.*;
import java.util.*;

public class GraphB {
  public static void main(String[] args) {
    GraphA g = GraphA.read();
    System.out.println(g.order().size() == g.edges.size() ? "no" : "yes");
  }
}
