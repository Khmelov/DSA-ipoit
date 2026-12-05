package by.it.group510971.bruyevich.lesson01;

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
        if (n < 0 || m <= 0) throw new IllegalArgumentException();
        long a = 0, b = 1 % m;
        if (n == 0) return 0;
        int top = 63 - Long.numberOfLeadingZeros(n);
        for (int bit = top; bit >= 0; bit--) {
            long c = (a * ((2 * b - a + m) % m)) % m;
            long d = ((a * a) % m + (b * b) % m) % m;
            if (((n >>> bit) & 1) == 0) {
                a = c;
                b = d;
            } else {
                a = d;
                b = (c + d) % m;
            }
        }
        return a;
    }


}

