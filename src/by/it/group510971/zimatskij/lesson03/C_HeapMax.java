package by.it.group510971.zimatskij.lesson03;

import java.io.*;
import java.util.*;

public class C_HeapMax {
  Long findMaxValue(InputStream stream) {
    Scanner in = new Scanner(stream);
    long[] heap = new long[in.nextInt()];
    int size = 0;
    Long best = null;
    for (int k = 0; k < heap.length; k++) {
      if (in.next().equalsIgnoreCase("Insert")) {
        long x = in.nextLong();
        int i = size++;
        while (i > 0 && heap[(i - 1) / 2] < x) {
          heap[i] = heap[(i - 1) / 2];
          i = (i - 1) / 2;
        }
        heap[i] = x;
      } else if (size > 0) {
        System.out.println(heap[0]);
        if (best == null || heap[0] > best) best = heap[0];
        long x = heap[--size];
        int i = 0;
        while (2 * i + 1 < size) {
          int j = 2 * i + 1;
          if (j + 1 < size && heap[j + 1] > heap[j]) j++;
          if (heap[j] <= x) break;
          heap[i] = heap[j];
          i = j;
        }
        heap[i] = x;
      }
    }
    return best;
  }

  public static void main(String[] args) {
    new C_HeapMax().findMaxValue(System.in);
  }
}
