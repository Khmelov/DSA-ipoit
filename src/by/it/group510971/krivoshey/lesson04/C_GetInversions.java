package by.it.group510971.krivoshey.lesson04;

import java.io.FileNotFoundException;
import java.io.InputStream;
import java.util.Random;
import java.util.Scanner;
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.RecursiveTask;

/*
Рассчитать число инверсий одномерного массива.
Сложность алгоритма должна быть не хуже, чем O(n log n)

Первая строка содержит число 1<=n<=10000,
вторая - массив A[1…n], содержащий натуральные числа, не превосходящие 10E9.
Необходимо посчитать число пар индексов 1<=i<j<n, для которых A[i]>A[j].

    (Такая пара элементов называется инверсией массива.
    Количество инверсий в массиве является в некотором смысле
    его мерой неупорядоченности: например, в упорядоченном по неубыванию
    массиве инверсий нет вообще, а в массиве, упорядоченном по убыванию,
    инверсию образуют каждые (т.е. любые) два элемента.
    )

Sample Input:
5
2 3 9 2 9
Sample Output:
2

Головоломка (т.е. не обязательно).
Попробуйте обеспечить скорость лучше, чем O(n log n) за счет многопоточности.
Докажите рост производительности замерами времени.
Большой тестовый массив можно прочитать свой или сгенерировать его программно.
*/


public class C_GetInversions {

    public static void main(String[] args) throws FileNotFoundException {
        InputStream stream = C_GetInversions.class.getResourceAsStream("dataC.txt");
        C_GetInversions instance = new C_GetInversions();
        //long startTime = System.currentTimeMillis();
        int result = instance.calc(stream);
        //long finishTime = System.currentTimeMillis();
        System.out.println(result);
        instance.compareSpeed(4_000_000);
    }

    int calc(InputStream stream) throws FileNotFoundException {
        //подготовка к чтению данных
        Scanner scanner = new Scanner(stream);
        //!!!!!!!!!!!!!!!!!!!!!!!!!     НАЧАЛО ЗАДАЧИ     !!!!!!!!!!!!!!!!!!!!!!!!
        //размер массива
        int n = scanner.nextInt();
        //сам массив
        int[] a = new int[n];
        for (int i = 0; i < n; i++) {
            a[i] = scanner.nextInt();
        }
        //n<=10000, значит инверсий не больше n*(n-1)/2 = 49995000 и результат помещается в int
        int result = (int) countInversions(a, new int[n], 0, n - 1);
        //!!!!!!!!!!!!!!!!!!!!!!!!!     КОНЕЦ ЗАДАЧИ     !!!!!!!!!!!!!!!!!!!!!!!!!
        return result;
    }

    //сортирует a[left..right] слиянием и возвращает число инверсий на этом отрезке
    private static long countInversions(int[] a, int[] buffer, int left, int right) {
        if (left >= right) {
            return 0;
        }
        int middle = (left + right) >>> 1;
        return countInversions(a, buffer, left, middle)
               + countInversions(a, buffer, middle + 1, right)
               + merge(a, buffer, left, middle, right);
    }

    //если элемент правой половины встал раньше остатка левой,
    //то он образует инверсию с каждым элементом этого остатка
    private static long merge(int[] a, int[] buffer, int left, int middle, int right) {
        System.arraycopy(a, left, buffer, left, right - left + 1);
        long inversions = 0;
        int i = left;
        int j = middle + 1;
        for (int k = left; k <= right; k++) {
            if (j > right || (i <= middle && buffer[i] <= buffer[j])) {
                a[k] = buffer[i++];
            } else {
                a[k] = buffer[j++];
                inversions += middle - i + 1;
            }
        }
        return inversions;
    }

    //!!!!!!!!!!!!!!!!!!!!!!!!!     ГОЛОВОЛОМКА (необязательная часть)     !!!!!!!!!!!!!!!!!!!!!!!!!
    //половины массива не пересекаются, поэтому их можно обрабатывать в разных потоках
    private static class InversionTask extends RecursiveTask<Long> {
        //меньшие отрезки выгоднее считать одним потоком
        private static final int THRESHOLD = 1 << 14;
        private final int[] a;
        private final int[] buffer;
        private final int left;
        private final int right;

        InversionTask(int[] a, int[] buffer, int left, int right) {
            this.a = a;
            this.buffer = buffer;
            this.left = left;
            this.right = right;
        }

        @Override
        protected Long compute() {
            if (right - left < THRESHOLD) {
                return countInversions(a, buffer, left, right);
            }
            int middle = (left + right) >>> 1;
            InversionTask leftTask = new InversionTask(a, buffer, left, middle);
            InversionTask rightTask = new InversionTask(a, buffer, middle + 1, right);
            leftTask.fork();
            long inversions = rightTask.compute() + leftTask.join();
            return inversions + merge(a, buffer, left, middle, right);
        }
    }

    long calcParallel(int[] a) {
        InversionTask task = new InversionTask(a, new int[a.length], 0, a.length - 1);
        return ForkJoinPool.commonPool().invoke(task);
    }

    //замер времени на случайном массиве, первые прогоны нужны для разогрева JVM
    private void compareSpeed(int size) {
        int[] source = new Random(1).ints(size, 0, 1_000_000_000).toArray();
        for (int pass = 1; pass <= 3; pass++) {
            int[] first = source.clone();
            int[] second = source.clone();
            long start = System.nanoTime();
            long single = countInversions(first, new int[size], 0, size - 1);
            long middle = System.nanoTime();
            long parallel = calcParallel(second);
            long finish = System.nanoTime();
            System.out.printf("n=%d: один поток %d мс, несколько потоков %d мс, ответы совпали: %b%n",
                    size, (middle - start) / 1_000_000, (finish - middle) / 1_000_000, single == parallel);
        }
    }
}
