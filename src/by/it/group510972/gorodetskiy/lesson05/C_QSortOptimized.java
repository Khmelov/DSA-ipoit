package by.it.group510972.gorodetskiy.lesson05;

import java.io.FileNotFoundException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.Scanner;

/*
Видеорегистраторы и площадь 2.
Условие то же что и в задаче А.

        По сравнению с задачей A доработайте алгоритм так, чтобы
        1) он оптимально использовал время и память:
            - за стек отвечает элиминация хвостовой рекурсии
            - за сам массив отрезков - сортировка на месте
            - рекурсивные вызовы должны проводиться на основе 3-разбиения

        2) при поиске подходящих отрезков для точки реализуйте метод бинарного поиска
        для первого отрезка решения, а затем найдите оставшуюся часть решения
        (т.е. отрезков, подходящих для точки, может быть много)

    Sample Input:
    2 3
    0 5
    7 10
    1 6 11
    Sample Output:
    1 0 0

*/


public class C_QSortOptimized {

    public static void main(String[] args) throws FileNotFoundException {
        InputStream stream = C_QSortOptimized.class.getResourceAsStream("dataC.txt");
        C_QSortOptimized instance = new C_QSortOptimized();
        int[] result = instance.getAccessory2(stream);
        for (int index : result) {
            System.out.print(index + " ");
        }
    }

    int[] getAccessory2(InputStream stream) throws FileNotFoundException {
        Scanner scanner = new Scanner(stream);
        int n = scanner.nextInt(), m = scanner.nextInt();
        Segment[] segments = new Segment[n];
        for (int i = 0; i < n; i++) {
            int a = scanner.nextInt(), b = scanner.nextInt();
            segments[i] = new Segment(Math.min(a, b), Math.max(a, b));
        }
        sort(segments, 0, n - 1, A_QSort.depthLimit(n));

        int[] prefixMaxEnd = new int[n], ends = new int[n];
        int maxEnd = Integer.MIN_VALUE;
        for (int i = 0; i < n; i++) {
            ends[i] = segments[i].end;
            prefixMaxEnd[i] = maxEnd = Math.max(maxEnd, ends[i]);
        }
        Arrays.sort(ends);

        int[] result = new int[m];
        for (int i = 0; i < m; i++) {
            int point = scanner.nextInt();
            int first = A_QSort.bound(prefixMaxEnd, point, false);
            if (first < n && segments[first].start <= point) {
                // Среди начавшихся отрезков исключаем закончившиеся строго до точки.
                result[i] = startsThrough(segments, first, point) - A_QSort.bound(ends, point, false);
            }
        }
        return result;
    }

    private static int startsThrough(Segment[] segments, int first, int point) {
        int low = first + 1, high = segments.length;
        while (low < high) {
            int mid = low + (high - low) / 2;
            if (segments[mid].start <= point) low = mid + 1;
            else high = mid;
        }
        return low;
    }

    record Segment(int start, int end) {}

    static void sort(Segment[] a, int low, int high, int depth) {
        while (low < high) {
            if (depth-- == 0) {
                heapSort(a, low, high);
                return;
            }
            int pivot = a[low + (high - low) / 2].start;
            int left = low, right = high, i = low;
            while (i <= right) {
                if (a[i].start < pivot) swap(a, left++, i++);
                else if (a[i].start > pivot) swap(a, i, right--);
                else i++;
            }
            if (left - low < high - right) {
                sort(a, low, left - 1, depth);
                low = right + 1;
            } else {
                sort(a, right + 1, high, depth);
                high = left - 1;
            }
        }
    }

    private static void heapSort(Segment[] a, int offset, int high) {
        int size = high - offset + 1;
        for (int i = size / 2 - 1; i >= 0; i--) siftDown(a, offset, i, size);
        for (int i = size - 1; i > 0; i--) {
            swap(a, offset, offset + i);
            siftDown(a, offset, 0, i);
        }
    }

    private static void siftDown(Segment[] a, int offset, int root, int size) {
        while (root < size / 2) {
            int child = 2 * root + 1;
            if (child + 1 < size && a[offset + child + 1].start > a[offset + child].start) child++;
            if (a[offset + root].start >= a[offset + child].start) break;
            swap(a, offset + root, offset + child);
            root = child;
        }
    }

    private static void swap(Segment[] a, int i, int j) {
        Segment value = a[i];
        a[i] = a[j];
        a[j] = value;
    }
}
