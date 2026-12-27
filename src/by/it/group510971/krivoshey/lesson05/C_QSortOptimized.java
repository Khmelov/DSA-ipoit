package by.it.group510971.krivoshey.lesson05;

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
        quickSort(segments, 0, n - 1);
        //maxStop[i] - самый поздний конец среди отрезков 0..i,
        //по нему видно, когда искать дальше уже нет смысла
        int[] maxStop = new int[n];
        for (int i = 0; i < n; i++) {
            maxStop[i] = i == 0 ? segments[i].stop : Math.max(maxStop[i - 1], segments[i].stop);
        }
        for (int i = 0; i < m; i++) {
            //первый отрезок решения ищем бинарным поиском,
            //остальные могут лежать только левее него
            int j = findLastStarted(segments, points[i]);
            while (j >= 0 && maxStop[j] >= points[i]) {
                if (segments[j].stop >= points[i]) {
                    result[i]++;
                }
                j--;
            }
        }
        //!!!!!!!!!!!!!!!!!!!!!!!!!     КОНЕЦ ЗАДАЧИ     !!!!!!!!!!!!!!!!!!!!!!!!!
        return result;
    }

    //быстрая сортировка на месте с 3-разбиением: [меньше опорного | равные | больше]
    private void quickSort(Segment[] a, int left, int right) {
        while (left < right) {
            Segment pivot = a[(left + right) >>> 1];
            int less = left;            //a[left..less-1] меньше опорного
            int greater = right;        //a[greater+1..right] больше опорного
            int i = left;
            while (i <= greater) {
                int compare = a[i].compareTo(pivot);
                if (compare < 0) {
                    swap(a, i++, less++);
                } else if (compare > 0) {
                    swap(a, i, greater--);
                } else {
                    i++;
                }
            }
            //элиминация хвостовой рекурсии: рекурсивно сортируем меньшую часть,
            //а большую - в этом же цикле, поэтому глубина стека не больше log2(n)
            if (less - left < right - greater) {
                quickSort(a, left, less - 1);
                left = greater + 1;
            } else {
                quickSort(a, greater + 1, right);
                right = less - 1;
            }
        }
    }

    private void swap(Segment[] a, int i, int j) {
        Segment temp = a[i];
        a[i] = a[j];
        a[j] = temp;
    }

    //индекс последнего отрезка, который начался не позже точки, или -1
    private int findLastStarted(Segment[] segments, int point) {
        int left = 0;
        int right = segments.length - 1;
        while (left <= right) {
            int middle = (left + right) >>> 1;
            if (segments[middle].start <= point) {
                left = middle + 1;
            } else {
                right = middle - 1;
            }
        }
        return right;
    }

    //отрезок
    private class Segment implements Comparable<Segment> {
        int start;
        int stop;

        Segment(int start, int stop) {
            //концы отрезка могут прийти в обратном порядке
            this.start = Math.min(start, stop);
            this.stop = Math.max(start, stop);
        }

        @Override
        public int compareTo(Segment o) {
            //раньше идет отрезок, который раньше начался
            return Integer.compare(start, o.start);
        }
    }

}
