package by.it.group510971.m_dunay.lesson05;

import java.io.FileNotFoundException;
import java.io.InputStream;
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
        //подготовка к чтению данных
        Scanner scanner = new Scanner(stream);
        //!!!!!!!!!!!!!!!!!!!!!!!!! НАЧАЛО ЗАДАЧИ !!!!!!!!!!!!!!!!!!!!!!!!!
        //число отрезков отсортированного массива
        int n = scanner.nextInt();
        Segment[] segments = new Segment[n];
        //число точек
        int m = scanner.nextInt();
        int[] points = new int[m];
        int[] result = new int[m];

        //читаем сами отрезки
        for (int i = 0; i < n; i++) {
            //читаем начало и конец каждого отрезка
            segments[i] = new Segment(scanner.nextInt(), scanner.nextInt());
        }
        //читаем точки
        for (int i = 0; i < m; i++) {
            points[i] = scanner.nextInt();
        }
        //тут реализуйте логику задачи с применением быстрой сортировки
        //в классе отрезка Segment реализуйте нужный для этой задачи компаратор
        // 1. Оптимизированная быстрая сортировка с 3-разбиением и элиминацией хвостовой рекурсии
        quickSort3Way(segments, 0, n - 1);

        // 2. Поиск подходящих отрезков для каждой точки через бинарный поиск
        for (int i = 0; i < m; i++) {
            int p = points[i];

            // Находим индекс последнего отрезка, у которого start <= p
            int left = 0;
            int right = n - 1;
            int lastValidIndex = -1;

            while (left <= right) {
                int mid = left + (right - left) / 2;
                if (segments[mid].start <= p) {
                    lastValidIndex = mid;
                    left = mid + 1;
                } else {
                    right = mid - 1;
                }
            }

            // Идём влево от найденного индекса и считаем отрезки, которые ещё не закончились (stop >= p)
            int count = 0;
            for (int j = lastValidIndex; j >= 0; j--) {
                if (segments[j].stop >= p) {
                    count++;
                }
            }
            result[i] = count;
        }

        //!!!!!!!!!!!!!!!!!!!!!!!!!     КОНЕЦ ЗАДАЧИ     !!!!!!!!!!!!!!!!!!!!!!!!!
        return result;
    }

    private void quickSort3Way(Segment[] a, int low, int high) {
        // Цикл while устраняет хвостовую рекурсию
        while (low < high) {
            // Выбираем опорный элемент из середины, чтобы не деградировать на отсортированных массивах
            swap(a, low, low + (high - low) / 2);
            Segment pivot = a[low];

            // 3-разбиение: [low..lt-1] < pivot, [lt..gt] == pivot, [gt+1..high] > pivot
            int lt = low;
            int gt = high;
            int i = low + 1;

            while (i <= gt) {
                int cmp = a[i].compareTo(pivot);
                if (cmp < 0) {
                    swap(a, lt++, i++);
                } else if (cmp > 0) {
                    swap(a, i, gt--);
                } else {
                    i++;
                }
            }

            // Рекурсию вызываем только для меньшей половины (глубина стека не превысит O(log n)),
            // а большую обрабатываем на следующей итерации цикла while
            if (lt - low < high - gt) {
                quickSort3Way(a, low, lt - 1);
                low = gt + 1;
            } else {
                quickSort3Way(a, gt + 1, high);
                high = lt - 1;
            }
        }
    }

    private void swap(Segment[] a, int i, int j) {
        Segment temp = a[i];
        a[i] = a[j];
        a[j] = temp;
    }

    //отрезок
    private class Segment implements Comparable<Segment> {
        int start;
        int stop;

        Segment(int start, int stop) {
            this.start = start;
            this.stop = stop;
        }

        @Override
        public int compareTo(Segment o) {
            if (this.start != o.start) {
                return Integer.compare(this.start, o.start);
            }
            return Integer.compare(this.stop, o.stop);
        }
    }

}
