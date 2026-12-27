package by.it.group510971.krivoshey.lesson05;

import java.io.FileNotFoundException;
import java.io.InputStream;
import java.util.Scanner;

/*
Видеорегистраторы и площадь.
На площади установлена одна или несколько камер.
Известны данные о том, когда каждая из них включалась и выключалась (отрезки работы)
Известен список событий на площади (время начала каждого события).
Вам необходимо определить для каждого события сколько камер его записали.

В первой строке задано два целых числа:
    число включений камер (отрезки) 1<=n<=50000
    число событий (точки) 1<=m<=50000.

Следующие n строк содержат по два целых числа ai и bi (ai<=bi) -
координаты концов отрезков (время работы одной какой-то камеры).
Последняя строка содержит m целых чисел - координаты точек.
Все координаты не превышают 10E8 по модулю (!).

Точка считается принадлежащей отрезку, если она находится внутри него или на границе.

Для каждой точки в порядке их появления во вводе выведите,
скольким отрезкам она принадлежит.
    Sample Input:
    2 3
    0 5
    7 10
    1 6 11
    Sample Output:
    1 0 0

*/

public class A_QSort {

    public static void main(String[] args) throws FileNotFoundException {
        InputStream stream = A_QSort.class.getResourceAsStream("dataA.txt");
        A_QSort instance = new A_QSort();
        int[] result = instance.getAccessory(stream);
        for (int index : result) {
            System.out.print(index + " ");
        }
    }

    int[] getAccessory(InputStream stream) throws FileNotFoundException {
        //подготовка к чтению данных
        Scanner scanner = new Scanner(stream);
        //!!!!!!!!!!!!!!!!!!!!!!!!!     НАЧАЛО ЗАДАЧИ     !!!!!!!!!!!!!!!!!!!!!!!!!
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
        //отрезок содержит точку, если start <= point <= stop. Поэтому из числа отрезков,
        //которые уже начались, вычтем число отрезков, которые закончились раньше точки
        int[] stops = new int[n];
        for (int i = 0; i < n; i++) {
            stops[i] = segments[i].stop;
        }
        quickSort(segments, 0, n - 1);
        quickSort(stops, 0, n - 1);
        for (int i = 0; i < m; i++) {
            result[i] = countStarted(segments, points[i]) - countFinished(stops, points[i]);
        }
        //!!!!!!!!!!!!!!!!!!!!!!!!!     КОНЕЦ ЗАДАЧИ     !!!!!!!!!!!!!!!!!!!!!!!!!
        return result;
    }

    //быстрая сортировка отрезков по компаратору (разбиение Хоара)
    private void quickSort(Segment[] a, int left, int right) {
        if (left >= right) {
            return;
        }
        Segment pivot = a[(left + right) >>> 1];
        int i = left;
        int j = right;
        while (i <= j) {
            while (a[i].compareTo(pivot) < 0) i++;
            while (a[j].compareTo(pivot) > 0) j--;
            if (i <= j) {
                Segment temp = a[i];
                a[i++] = a[j];
                a[j--] = temp;
            }
        }
        quickSort(a, left, j);
        quickSort(a, i, right);
    }

    //то же самое для массива концов
    private void quickSort(int[] a, int left, int right) {
        if (left >= right) {
            return;
        }
        int pivot = a[(left + right) >>> 1];
        int i = left;
        int j = right;
        while (i <= j) {
            while (a[i] < pivot) i++;
            while (a[j] > pivot) j--;
            if (i <= j) {
                int temp = a[i];
                a[i++] = a[j];
                a[j--] = temp;
            }
        }
        quickSort(a, left, j);
        quickSort(a, i, right);
    }

    //сколько отрезков началось не позже точки (start <= point)
    private int countStarted(Segment[] segments, int point) {
        int left = 0;
        int right = segments.length;
        while (left < right) {
            int middle = (left + right) >>> 1;
            if (segments[middle].start <= point) {
                left = middle + 1;
            } else {
                right = middle;
            }
        }
        return left;
    }

    //сколько отрезков закончилось до точки (stop < point)
    private int countFinished(int[] stops, int point) {
        int left = 0;
        int right = stops.length;
        while (left < right) {
            int middle = (left + right) >>> 1;
            if (stops[middle] < point) {
                left = middle + 1;
            } else {
                right = middle;
            }
        }
        return left;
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
