package by.it.group510971.stryhelski.lesson01;

import java.math.BigInteger;

/*
 * Вам необходимо выполнить способ вычисления чисел Фибоначчи со вспомогательным массивом
 * без ограничений на размер результата (BigInteger)
 */

public class FiboB {

    private long startTime = System.currentTimeMillis();

    public static void main(String[] args) {
        // вычисление чисел простым быстрым методом
        FiboB fibo = new FiboB();
        int n = 55555;
        System.out.printf("fastB(%d)=%d \n\t time=%d \n\n", n, fibo.fastB(n), fibo.time());
    }

    private long time() {
        return System.currentTimeMillis() - startTime;
    }

    BigInteger fastB(Integer n) {
        // Для следующего числа достаточно двух предыдущих.
        BigInteger[] pair = {BigInteger.ZERO, BigInteger.ONE};
        for (int i = 2; i <= n; i++) pair[i % 2] = pair[0].add(pair[1]);
        return pair[n % 2];
    }
}
