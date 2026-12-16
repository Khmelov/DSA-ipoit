package by.it.group510971.stryhelski.lesson01;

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
        long a = 0, b = 1;
        // Пара F(k), F(k+1) после обработки очередного бита n.
        for (long bit = Long.highestOneBit(n); bit != 0; bit >>>= 1) {
            long even = a * (2 * b - a + m) % m, odd = (a * a + b * b) % m;
            if ((n & bit) == 0) {
                a = even;
                b = odd;
            } else {
                a = odd;
                b = (even + odd) % m;
            }
        }
        return a;
    }
}
