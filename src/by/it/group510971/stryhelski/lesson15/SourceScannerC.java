package by.it.group510971.stryhelski.lesson15;

import java.io.*;
import java.nio.file.Path;
import java.util.*;

public class SourceScannerC {

    private static final int LIMIT = 10;

    // Считаем только полосу с отклонением меньше LIMIT от диагонали.
    static boolean similar(String a, String b) {
        int n = a.length(), m = b.length();
        if (Math.abs(n - m) >= LIMIT) return false;
        if (a.equals(b)) return true;
        int[] prev = new int[m + 1], row = new int[m + 1];
        for (int j = 0; j <= m; j++) prev[j] = j;
        for (int i = 1; i <= n; i++) {
            int lo = Math.max(1, i - LIMIT + 1), hi = Math.min(m, i + LIMIT - 1);
            row[0] = i;
            if (lo > 1) row[lo - 1] = LIMIT;
            if (hi < m) row[hi + 1] = LIMIT;
            int best = row[0];
            for (int j = lo; j <= hi; j++) {
                int change = prev[j - 1] + (a.charAt(i - 1) == b.charAt(j - 1) ? 0 : 1);
                row[j] = Math.min(change, 1 + Math.min(prev[j], row[j - 1]));
                best = Math.min(best, row[j]);
            }
            if (best >= LIMIT) return false;
            int[] temp = prev;
            prev = row;
            row = temp;
        }
        return prev[m] < LIMIT;
    }

    static Map<String, Set<String>> copies(Path root) throws IOException {
        var files = SourceScannerA.read(root, 3);
        files.sort(Comparator.comparingInt(s -> s.text().length()));
        Map<String, Set<String>> result = new TreeMap<>();
        for (int i = 0; i < files.size(); i++) {
            var a = files.get(i);
            for (int j = i + 1; j < files.size(); j++) {
                var b = files.get(j);
                if (b.text().length() - a.text().length() >= LIMIT) break;
                if (similar(a.text(), b.text())) {
                    result.computeIfAbsent(a.path(), k -> new TreeSet<>()).add(b.path());
                    result.computeIfAbsent(b.path(), k -> new TreeSet<>()).add(a.path());
                }
            }
        }
        return result;
    }

    public static void main(String[] args) throws IOException {
        copies(Path.of("src"))
                .forEach(
                        (path, matches) -> {
                            System.out.println(path);
                            matches.forEach(System.out::println);
                            System.out.println();
                        });
    }
}
