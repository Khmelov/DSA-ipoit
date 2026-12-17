package by.it.group510971.kolyadich.lesson05;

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
        //тут реализуйте логику задачи с применением быстрой сортировки
        //в классе отрезка Segment реализуйте нужный для этой задачи компаратор

        //Для точки x ответ равен:
        //(количество начал отрезков <= x) - (количество концов отрезков < x).
        //Концы сравниваются строго, потому что граница отрезка включается.
        int[] starts = new int[n];
        int[] stops = new int[n];
        for (int i = 0; i < n; i++) {
            starts[i] = segments[i].start;
            stops[i] = segments[i].stop;
        }

        quickSort(starts, 0, n - 1);
        quickSort(stops, 0, n - 1);

        for (int i = 0; i < m; i++) {
            int startedBeforePoint = upperBound(starts, points[i]);
            int finishedBeforePoint = lowerBound(stops, points[i]);
            result[i] = startedBeforePoint - finishedBeforePoint;
        }

        //!!!!!!!!!!!!!!!!!!!!!!!!!     КОНЕЦ ЗАДАЧИ     !!!!!!!!!!!!!!!!!!!!!!!!!
        return result;
    }

    //Быстрая сортировка с трехсторонним разбиением. Она хорошо работает
    //и на массивах с большим количеством одинаковых координат.
    private void quickSort(int[] array, int left, int right) {
        while (left < right) {
            if (right - left < 16) {
                insertionSort(array, left, right);
                return;
            }

            int middle = left + (right - left) / 2;
            int pivot = medianOfThree(array[left], array[middle], array[right]);
            int less = left;
            int current = left;
            int greater = right;

            while (current <= greater) {
                if (array[current] < pivot) {
                    swap(array, less, current);
                    less++;
                    current++;
                } else if (array[current] > pivot) {
                    swap(array, current, greater);
                    greater--;
                } else {
                    current++;
                }
            }

            //Рекурсивно сортируется меньшая часть, а переход к большей
            //выполняется циклом. Это ограничивает глубину стека.
            if (less - left < right - greater) {
                quickSort(array, left, less - 1);
                left = greater + 1;
            } else {
                quickSort(array, greater + 1, right);
                right = less - 1;
            }
        }
    }

    private int medianOfThree(int first, int second, int third) {
        if ((first <= second && second <= third) || (third <= second && second <= first)) {
            return second;
        }
        if ((second <= first && first <= third) || (third <= first && first <= second)) {
            return first;
        }
        return third;
    }

    private void insertionSort(int[] array, int left, int right) {
        for (int i = left + 1; i <= right; i++) {
            int value = array[i];
            int j = i - 1;
            while (j >= left && array[j] > value) {
                array[j + 1] = array[j];
                j--;
            }
            array[j + 1] = value;
        }
    }

    private void swap(int[] array, int first, int second) {
        int temp = array[first];
        array[first] = array[second];
        array[second] = temp;
    }

    //Индекс первого элемента, который больше value. Одновременно это
    //количество элементов, меньших или равных value.
    private int upperBound(int[] array, int value) {
        int left = 0;
        int right = array.length;
        while (left < right) {
            int middle = left + (right - left) / 2;
            if (array[middle] <= value) {
                left = middle + 1;
            } else {
                right = middle;
            }
        }
        return left;
    }

    //Индекс первого элемента, который не меньше value. Одновременно это
    //количество элементов, строго меньших value.
    private int lowerBound(int[] array, int value) {
        int left = 0;
        int right = array.length;
        while (left < right) {
            int middle = left + (right - left) / 2;
            if (array[middle] < value) {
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
            if (start <= stop) {
                this.start = start;
                this.stop = stop;
            } else {
                this.start = stop;
                this.stop = start;
            }
        }

        @Override
        public int compareTo(Segment o) {
            int result = Integer.compare(start, o.start);
            return result != 0 ? result : Integer.compare(stop, o.stop);
        }
    }

}
