package by.it.group510971.kolyadich.lesson01;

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
        if (n < 0) {
            throw new IllegalArgumentException("n must be non-negative");
        }
        if (m <= 0) {
            throw new IllegalArgumentException("m must be positive");
        }

        long previous = 0;
        long current = 1 % m;
        for (int bit = Long.SIZE - 1; bit >= 0; bit--) {
            long doubledIndexCoefficient = (2 * current - previous) % m;
            if (doubledIndexCoefficient < 0) {
                doubledIndexCoefficient += m;
            }
            long even = previous * doubledIndexCoefficient % m;
            long odd = (previous * previous + current * current) % m;

            if (((n >>> bit) & 1L) == 0L) {
                previous = even;
                current = odd;
            } else {
                previous = odd;
                current = (even + odd) % m;
            }
        }
        return previous;
    }


}

