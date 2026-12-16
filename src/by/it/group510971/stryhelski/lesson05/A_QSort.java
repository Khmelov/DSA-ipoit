package by.it.group510971.stryhelski.lesson05;

import java.io.*;
import java.util.*;

public class A_QSort {
    public static void main(String[] args) {
        var solver = new A_QSort();
        var result = solver.getAccessory(A_QSort.class.getResourceAsStream("dataA.txt"));
        for (int value : result) System.out.print(value + " ");
        System.out.println();
    }

    int[] getAccessory(InputStream stream) {
        Scanner in = new Scanner(stream);
        int n = in.nextInt(), m = in.nextInt();
        int[] starts = new int[n], ends = new int[n], result = new int[m];
        for (int i = 0; i < n; i++) {
            starts[i] = in.nextInt();
            ends[i] = in.nextInt();
        }
        sort(starts, 0, n - 1);
        sort(ends, 0, n - 1);
        for (int i = 0; i < m; i++) {
            int x = in.nextInt();
            // Учитываем начала до x включительно и концы строго до x.
            result[i] = A_QSort.bound(starts, x, true) - A_QSort.bound(ends, x, false);
        }
        return result;
    }

    static void sort(int[] a, int lo, int hi) {
        while (lo < hi) {
            int pivot = a[java.util.concurrent.ThreadLocalRandom.current().nextInt(lo, hi + 1)];
            int left = lo, right = hi;
            while (left <= right) {
                while (a[left] < pivot) left++;
                while (a[right] > pivot) right--;
                if (left <= right) swap(a, left++, right--);
            }
            int lastLeft = right, firstRight = left;
            // Рекурсия только для меньшей части.
            if (lastLeft - lo < hi - firstRight) {
                sort(a, lo, lastLeft);
                lo = firstRight;
            } else {
                sort(a, firstRight, hi);
                hi = lastLeft;
            }
        }
    }

    private static void swap(int[] a, int i, int j) {
        int temp = a[i];
        a[i] = a[j];
        a[j] = temp;
    }

    static int bound(int[] a, int x, boolean inclusive) {
        int lo = 0, hi = a.length;
        while (lo < hi) {
            int mid = (lo + hi) >>> 1;
            if (a[mid] < x || inclusive && a[mid] == x) lo = mid + 1;
            else hi = mid;
        }
        return lo;
    }
}
