package by.it.group510971.zimatskij.lesson01;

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
    BigInteger a = BigInteger.ZERO, b = BigInteger.ONE;
    while (n-- > 0) {
      var next = a.add(b);
      a = b;
      b = next;
    }
    return a;
  }
}
