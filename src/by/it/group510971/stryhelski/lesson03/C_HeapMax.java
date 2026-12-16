package by.it.group510971.stryhelski.lesson03;

import java.io.*;
import java.util.*;

public class C_HeapMax {
    public static void main(String[] args) {
        var solver = new C_HeapMax();
        solver.findMaxValue(C_HeapMax.class.getResourceAsStream("dataC.txt"));
    }

    Long findMaxValue(InputStream stream) {
        Scanner in = new Scanner(stream);
        ArrayList<Long> heap = new ArrayList<>();
        long max = 0;
        for (int n = in.nextInt(); n > 0; n--) {
            if (in.next().equals("Insert")) {
                long value = in.nextLong();
                int i = heap.size();
                heap.add(value);
                while (i > 0 && heap.get((i - 1) / 2) < value) {
                    heap.set(i, heap.get((i - 1) / 2));
                    i = (i - 1) / 2;
                }
                heap.set(i, value);
            } else {
                long top = heap.getFirst();
                System.out.println(top);
                max = Math.max(max, top);
                long last = heap.removeLast();
                if (heap.isEmpty()) continue;
                int i = 0;
                while (2 * i + 1 < heap.size()) {
                    int child = 2 * i + 1;
                    if (child + 1 < heap.size() && heap.get(child + 1) > heap.get(child)) child++;
                    if (heap.get(child) <= last) break;
                    heap.set(i, heap.get(child));
                    i = child;
                }
                heap.set(i, last);
            }
        }
        return max;
    }
}
