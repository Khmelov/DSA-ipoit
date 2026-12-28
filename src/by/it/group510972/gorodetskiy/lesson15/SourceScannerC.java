package by.it.group510972.gorodetskiy.lesson15;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.TreeMap;
import java.util.TreeSet;

public class SourceScannerC {
    private static final int LIMIT = 9;
    private record Text(String content, List<String> paths) {}

    public static void main(String[] args) throws IOException {
        var groups = new HashMap<String, List<String>>();
        for (var source : SourceFiles.read(true)) {
            String text = SourceFiles.singleLine(source.text());
            groups.computeIfAbsent(text, key -> new ArrayList<>()).add(source.path());
        }
        List<Text> texts = new ArrayList<>();
        groups.forEach((text, paths) -> texts.add(new Text(text, paths)));
        texts.sort(Comparator.comparingInt(text -> text.content().length()));

        var matches = new TreeMap<String, TreeSet<String>>();
        for (int i = 0; i < texts.size(); i++) {
            Text left = texts.get(i);
            for (int j = i; j < texts.size(); j++) {
                Text right = texts.get(j);
                if (right.content.length() - left.content.length() > LIMIT) break;
                if (i != j && !similar(left.content, right.content)) continue;
                for (String a : left.paths) {
                    for (String b : right.paths) {
                        if (!a.equals(b)) {
                            matches.computeIfAbsent(a, path -> new TreeSet<>()).add(b);
                            matches.computeIfAbsent(b, path -> new TreeSet<>()).add(a);
                        }
                    }
                }
            }
        }
        matches.forEach((path, copies) -> {
            System.out.println(path);
            copies.forEach(System.out::println);
        });
    }

    static boolean similar(String left, String right) {
        int n = left.length(), m = right.length(), start = 0;
        if (Math.abs(n - m) > LIMIT) return false;
        while (start < n && start < m && left.charAt(start) == right.charAt(start)) start++;
        while (n > start && m > start && left.charAt(n - 1) == right.charAt(m - 1)) {
            n--;
            m--;
        }
        n -= start;
        m -= start;
        if (n == 0 || m == 0) return Math.max(n, m) <= LIMIT;

        int[] previous = new int[m + 1], current = new int[m + 1];
        for (int j = 0; j <= Math.min(m, LIMIT + 1); j++) previous[j] = j;
        for (int i = 1; i <= n; i++) {
            int from = Math.max(1, i - LIMIT), to = Math.min(m, i + LIMIT);
            current[from - 1] = from == 1 ? i : LIMIT + 1;
            int best = current[from - 1];
            for (int j = from; j <= to; j++) {
                int replace = previous[j - 1] + (left.charAt(start + i - 1) == right.charAt(start + j - 1) ? 0 : 1);
                current[j] = Math.min(replace, 1 + Math.min(previous[j], current[j - 1]));
                best = Math.min(best, current[j]);
            }
            if (best > LIMIT) return false;
            if (to < m) current[to + 1] = LIMIT + 1;
            int[] swap = previous;
            previous = current;
            current = swap;
        }
        return previous[m] <= LIMIT;
    }
}
