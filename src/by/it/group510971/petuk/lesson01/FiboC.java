package by.it.group510971.petuk.lesson01;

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
        // Шаг 1: найти период Пизано для m
        long prev = 0;   // F(0) mod m
        long curr = 1;   // F(1) mod m
        int period = 0;

        // Период Пизано для m>=2 всегда существует и не превосходит 6*m
        do {
            long next = (prev + curr) % m;
            prev = curr;
            curr = next;
            period++;
        } while (!(prev == 0 && curr == 1));

        // Теперь period = длина периода Пизано для m
        // Шаг 2: сводим n по модулю периода
        long reducedN = n % period;

        // Шаг 3: вычисляем F(reducedN) mod m итеративно
        if (reducedN == 0) {
            return 0;
        }
        long a = 0; // F(0)
        long b = 1; // F(1)
        for (long i = 2; i <= reducedN; i++) {
            long c = (a + b) % m;
            a = b;
            b = c;
        }
        return b;
    }


}

