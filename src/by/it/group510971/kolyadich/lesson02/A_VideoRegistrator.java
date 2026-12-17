package by.it.group510971.kolyadich.lesson02;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
/*
Даны события events
реализуйте метод calcStartTimes, так, чтобы число включений регистратора на
заданный период времени (1) было минимальным, а все события events
были зарегистрированы.
Алгоритм жадный. Для реализации обдумайте надежный шаг.
*/

public class A_VideoRegistrator {

    public static void main(String[] args) {
        A_VideoRegistrator instance = new A_VideoRegistrator();
        double[] events = new double[]{1, 1.1, 1.6, 2.2, 2.4, 2.7, 3.9, 8.1, 9.1, 5.5, 3.7};
        List<Double> starts = instance.calcStartTimes(events, 1); //рассчитаем моменты старта, с длинной сеанса 1
        System.out.println(starts);                            //покажем моменты старта
    }

    //модификаторы доступа опущены для возможности тестирования
    List<Double> calcStartTimes(double[] events, double workDuration) {
        //events - события которые нужно зарегистрировать
        //timeWorkDuration время работы видеокамеры после старта
        List<Double> result;
        result = new ArrayList<>();
        int i = 0;                              //i - это индекс события events[i]
        //Подготовка к жадному поглощению массива событий:
        //работаем с отсортированной копией, чтобы не менять исходный массив
        //сортировка Arrays.sort обеспечит скорость алгоритма
        //C*(n log n) + C1*n = O(n log n)
        double[] sorted = Arrays.copyOf(events, events.length);
        Arrays.sort(sorted);

        //пока есть незарегистрированные события
        while (i < sorted.length) {
            //получим одно событие по левому краю
            //и запомним время старта видеокамеры
            double start = sorted[i];
            result.add(start);
            //вычислим момент окончания работы видеокамеры
            double end = start + workDuration;
            //маленькая поправка на ошибку округления double:
            //событие ровно на границе конца работы считается покрытым
            double eps = 1e-9 * Math.max(1.0, Math.abs(end));
            //и теперь пропустим все покрываемые события
            //за время до конца работы, увеличивая индекс
            while (i < sorted.length && sorted[i] <= end + eps) {
                i++;
            }
        }

        return result;                        //вернем итог
    }
}
