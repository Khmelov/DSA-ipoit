package by.it.group510971.bezruchko.lesson01;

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
        if (m == 1) {
            return 0;
        }

        // Ищем период Пизано для модуля m
        long a = 0;
        long b = 1;
        long period = 0;

        for (long i = 0; ; i++) {
            long next = (a + b) % m;
            a = b;
            b = next;

            if (a == 0 && b == 1) {
                period = i + 1;
                break;
            }
        }

        // Уменьшаем n с помощью периода
        long rem = n % period;

        // Считаем F_rem по модулю m
        a = 0;
        b = 1;

        for (long i = 0; i < rem; i++) {
            long next = (a + b) % m;
            a = b;
            b = next;
        }

        return a;

    }


}

