package by.it.group510971.bezruchko.lesson04;

import java.io.FileNotFoundException;
import java.io.InputStream;
import java.util.Scanner;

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
        System.out.print(result);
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
        int result = 0;
        //!!!!!!!!!!!!!!!!!!!!!!!!     тут ваше решение   !!!!!!!!!!!!!!!!!!!!!!!!

        // Считаем инверсии через сортировку слиянием.
        // Идея: при слиянии двух отсортированных половин,
        // если a[i] > a[j], то a[i] образует инверсию со всеми
        // оставшимися элементами правой половины от j до mid.
        // Их количество = mid - i + 1.
        //
        // Внутри используем long, чтобы не думать о переполнении,
        // хотя при n <= 10000 максимум инверсий ~ 5*10^7 и в int влезает.
        long inversions = mergeSortCount(a, 0, n - 1);
        result = (int) inversions;

        //!!!!!!!!!!!!!!!!!!!!!!!!!     КОНЕЦ ЗАДАЧИ     !!!!!!!!!!!!!!!!!!!!!!!!!
        return result;
    }

    // Рекурсивная сортировка слиянием на отрезке [lo, hi] включительно.
    // Возвращает количество инверсий внутри этого отрезка.
    private long mergeSortCount(int[] a, int lo, int hi) {
        if (lo >= hi) {
            return 0L; // отрезок из 0 или 1 элемента инверсий не содержит
        }

        int mid = lo + (hi - lo) / 2;

        long inv = 0L;
        inv += mergeSortCount(a, lo, mid);        // инверсии в левой половине
        inv += mergeSortCount(a, mid + 1, hi);    // инверсии в правой половине
        inv += mergeAndCount(a, lo, mid, hi);     // инверсии между половинами

        return inv;
    }

    // Сливает a[lo..mid] и a[mid+1..hi] в один отсортированный отрезок
    // и возвращает число инверсий между этими двумя половинами.
    private long mergeAndCount(int[] a, int lo, int mid, int hi) {
        int[] tmp = new int[hi - lo + 1];
        int i = lo;        // указатель по левой половине
        int j = mid + 1;   // указатель по правой половине
        int k = 0;         // указатель по буферу

        long inv = 0L;

        while (i <= mid && j <= hi) {
            if (a[i] <= a[j]) {
                // левый элемент не больше правого — инверсий с ним нет
                tmp[k++] = a[i++];
            } else {
                // a[i] > a[j] — значит a[i] больше всех элементов
                // правой половины от j до mid включительно
                inv += (mid - i + 1);
                tmp[k++] = a[j++];
            }
        }

        // дописываем остаток левой половины
        while (i <= mid) {
            tmp[k++] = a[i++];
        }

        // дописываем остаток правой половины
        while (j <= hi) {
            tmp[k++] = a[j++];
        }

        // копируем буфер обратно в исходный массив
        for (int t = 0; t < tmp.length; t++) {
            a[lo + t] = tmp[t];
        }

        return inv;
    }
}