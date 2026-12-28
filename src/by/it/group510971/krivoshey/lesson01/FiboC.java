package by.it.group510971.krivoshey.lesson01;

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
        //остатки чисел Фибоначчи по модулю m повторяются с периодом Пизано,
        //поэтому F(n) mod m = F(n mod period) mod m
        long rest = n % pisanoPeriod(m);
        long previous = 0;
        long current = 1;
        for (long i = 0; i < rest; i++) {
            long next = (previous + current) % m;
            previous = current;
            current = next;
        }
        return previous % m;
    }

    //период начинается заново, когда снова встретилась пара остатков 0, 1.
    //его длина не превышает 6*m, т.е. для m<=1E5 это не более 600 тысяч шагов
    private long pisanoPeriod(int m) {
        long previous = 0;
        long current = 1;
        long period = 0;
        do {
            long next = (previous + current) % m;
            previous = current;
            current = next;
            period++;
        } while (previous != 0 || current != 1);
        return period;
    }


}

