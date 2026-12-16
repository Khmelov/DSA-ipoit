package by.it.group510971.stryhelski.lesson14;

import java.util.*;

public class PointsA {
    public static void main(String[] args) {
        Scanner in = new Scanner(System.in);
        double distance = in.nextDouble();
        int n = in.nextInt();
        DisjointSets groups = new DisjointSets(n);
        record Point(double x, double y, double z) {
            double squaredDistance(Point p) {
                double dx = x - p.x, dy = y - p.y, dz = z - p.z;
                return dx * dx + dy * dy + dz * dz;
            }
        }
        Point[] points = new Point[n];
        for (int i = 0; i < n; i++) {
            points[i] = new Point(in.nextInt(), in.nextInt(), in.nextInt());
            for (int j = 0; j < i; j++)
                if (points[i].squaredDistance(points[j]) < distance * distance) groups.union(i, j);
        }
        groups.printSizes(false);
    }
}
