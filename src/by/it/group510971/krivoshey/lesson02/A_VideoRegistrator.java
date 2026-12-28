package by.it.group510971.krivoshey.lesson02;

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
        //подготовка к жадному поглощению массива событий: C*(n log n) + C1*n = O(n log n)
        //сортируем копию, чтобы не менять массив вызывающего кода
        double[] sorted = events.clone();
        Arrays.sort(sorted);

        //пока есть незарегистрированные события
        while (i < sorted.length) {
            //надежный шаг: включаем камеру точно в момент самого раннего события
            double start = sorted[i];
            result.add(start);
            //вычислим момент окончания работы видеокамеры
            double finish = start + workDuration;
            //и пропустим все события, которые она успеет записать
            while (i < sorted.length && sorted[i] <= finish) {
                i++;
            }
        }

        return result;                        //вернем итог
    }
}
