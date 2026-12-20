package by.it.group510971.m_dunay.lesson01;

import java.util.ArrayList;
import java.util.List;
/*
 * Даны целые числа 1<=n<=1E18 и 2<=m<=1E5,
 * необходимо найти остаток от деления n-го числа Фибоначчи на m
 * время расчета должно быть не более 2 секунд
 */

public class FiboC {

    private long startTime = System.currentTimeMillis();

    public static void main(String[] args) {
        FiboC fibo = new FiboC();
        int n = 55555;
        int m = 1000;
        System.out.printf("fasterC(%d)=%d \n\t time=%d \n\n", n, fibo.fasterC(n, m), fibo.time());
    }

    private long time() {
        return System.currentTimeMillis() - startTime;
    }

    long fasterC(long n, int m) {
        //Интуитивно найти решение не всегда просто и
        //возможно потребуется дополнительный поиск информации
        List<Long> pisano = new ArrayList<>();
        pisano.add(0L);
        pisano.add(1L);

        // Ищем период Пизано (максимальная длина периода не превышает 6 * m)
        for (int i = 2; i < m * 6; i++) {
            long next = (pisano.get(i - 1) + pisano.get(i - 2)) % m;
            pisano.add(next);

            // Период Пизано всегда начинается с последовательности 0, 1
            if (pisano.get(i) == 1 && pisano.get(i - 1) == 0) {
                // Удаляем два лишних элемента (0 и 1), с которых начинается следующий период
                pisano.remove(i);
                pisano.remove(i - 1);
                break;
            }
        }

        long period = pisano.size();
        int index = (int) (n % period);
        return pisano.get(index);
        // return -1L;
    }


}

