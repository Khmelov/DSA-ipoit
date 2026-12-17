package by.it.group510971.kolyadich.lesson05;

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

        //Сортируем сами отрезки на месте по началу (при равенстве - по концу).
        quickSort(segments, 0, n - 1);

        //Порядок концов отрезков не совпадает с порядком начал, поэтому
        //для бинарного поиска по концам нужна отдельная отсортированная копия.
        int[] stops = new int[n];
        for (int i = 0; i < n; i++) {
            stops[i] = segments[i].stop;
        }
        quickSort(stops, 0, n - 1);

        //Для точки x ответ равен:
        //(количество начал отрезков <= x) - (количество концов отрезков < x).
        //Оба количества находятся бинарным поиском, поэтому не требуется
        //линейный просмотр всех подходящих отрезков.
        for (int i = 0; i < m; i++) {
            int startedBeforePoint = upperBound(segments, points[i]);
            int finishedBeforePoint = lowerBound(stops, points[i]);
            result[i] = startedBeforePoint - finishedBeforePoint;
        }

        //!!!!!!!!!!!!!!!!!!!!!!!!!     КОНЕЦ ЗАДАЧИ     !!!!!!!!!!!!!!!!!!!!!!!!!
        return result;
    }

    //Оптимизированная быстрая сортировка отрезков: разбиение на три части,
    //сортировка на месте и замена одного рекурсивного вызова циклом.
    private void quickSort(Segment[] array, int left, int right) {
        while (left < right) {
            if (right - left < 16) {
                insertionSort(array, left, right);
                return;
            }

            int middle = left + (right - left) / 2;
            Segment pivot = medianOfThree(array[left], array[middle], array[right]);
            int less = left;
            int current = left;
            int greater = right;

            while (current <= greater) {
                int comparison = array[current].compareTo(pivot);
                if (comparison < 0) {
                    swap(array, less, current);
                    less++;
                    current++;
                } else if (comparison > 0) {
                    swap(array, current, greater);
                    greater--;
                } else {
                    current++;
                }
            }

            //Меньшая часть сортируется рекурсивно, а большая - на следующей
            //итерации. За счет этого глубина стека не превышает O(log n).
            if (less - left < right - greater) {
                quickSort(array, left, less - 1);
                left = greater + 1;
            } else {
                quickSort(array, greater + 1, right);
                right = less - 1;
            }
        }
    }

    //Та же оптимизированная сортировка для массива концов отрезков.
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

            if (less - left < right - greater) {
                quickSort(array, left, less - 1);
                left = greater + 1;
            } else {
                quickSort(array, greater + 1, right);
                right = less - 1;
            }
        }
    }

    private Segment medianOfThree(Segment first, Segment second, Segment third) {
        if (first.compareTo(second) > 0) {
            Segment temp = first;
            first = second;
            second = temp;
        }
        if (first.compareTo(third) > 0) {
            Segment temp = first;
            first = third;
            third = temp;
        }
        if (second.compareTo(third) > 0) {
            Segment temp = second;
            second = third;
            third = temp;
        }
        return second;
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

    private void insertionSort(Segment[] array, int left, int right) {
        for (int i = left + 1; i <= right; i++) {
            Segment value = array[i];
            int j = i - 1;
            while (j >= left && array[j].compareTo(value) > 0) {
                array[j + 1] = array[j];
                j--;
            }
            array[j + 1] = value;
        }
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

    private void swap(Segment[] array, int first, int second) {
        Segment temp = array[first];
        array[first] = array[second];
        array[second] = temp;
    }

    private void swap(int[] array, int first, int second) {
        int temp = array[first];
        array[first] = array[second];
        array[second] = temp;
    }

    //В отсортированных по началу отрезках возвращает первую позицию,
    //где start больше value. Это количество отрезков с start <= value.
    private int upperBound(Segment[] array, int value) {
        int left = 0;
        int right = array.length;
        while (left < right) {
            int middle = left + (right - left) / 2;
            if (array[middle].start <= value) {
                left = middle + 1;
            } else {
                right = middle;
            }
        }
        return left;
    }

    //Первая позиция конца, который не меньше value. Это количество
    //отрезков, которые завершились строго до точки.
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
    private class Segment implements Comparable {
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
        public int compareTo(Object o) {
            Segment other = (Segment) o;
            int result = Integer.compare(start, other.start);
            return result != 0 ? result : Integer.compare(stop, other.stop);
        }
    }

}
