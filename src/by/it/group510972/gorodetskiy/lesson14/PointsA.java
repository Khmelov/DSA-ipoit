package by.it.group510972.gorodetskiy.lesson14;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.RoundingMode;
import java.util.Scanner;

public class PointsA {
    private static final long MAX_SQUARE_ROOT = 3_037_000_499L;

    public static void main(String[] args) {
        DisjointSets.printSizes(clusterSizes(new Scanner(System.in)), false);
    }

    static int[] clusterSizes(Scanner scanner) {
        BigDecimal distance = scanner.nextBigDecimal();
        // Квадрат расстояния целый: сравнение с D² равносильно сравнению с ceil(D²).
        BigInteger limit = distance.signum() <= 0 ? BigInteger.ZERO
                : distance.pow(2).setScale(0, RoundingMode.CEILING).toBigIntegerExact();
        long smallLimit = limit.bitLength() <= 63 ? limit.longValue() : -1;
        int n = scanner.nextInt();
        int[][] points = new int[n][3];
        DisjointSets clusters = new DisjointSets(n);
        for (int i = 0; i < n; i++) {
            int[] p = points[i];
            for (int k = 0; k < p.length; k++) p[k] = scanner.nextInt();
            for (int j = 0; j < i; j++) {
                int[] q = points[j];
                if (within(p, q, limit, smallLimit)) clusters.union(i, j);
            }
        }
        return clusters.componentSizes();
    }

    private static boolean within(int[] a, int[] b, BigInteger limit, long remaining) {
        if (remaining < 0) {
            BigInteger sum = BigInteger.ZERO;
            for (int i = 0; i < a.length; i++) {
                sum = sum.add(BigInteger.valueOf((long) a[i] - b[i]).pow(2));
            }
            return sum.compareTo(limit) < 0;
        }
        for (int i = 0; i < a.length; i++) {
            long delta = (long) a[i] - b[i];
            if (Math.abs(delta) > MAX_SQUARE_ROOT || delta * delta >= remaining) return false;
            remaining -= delta * delta;
        }
        return true;
    }
}
