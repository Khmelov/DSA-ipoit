package by.it.group510971.bruyevich.lesson15;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

public class SourceScannerC {
    record Source(String path, String text, String[] lines) {
    }

    public static void main(String[] args) throws IOException {
        Path root = Path.of(System.getProperty("user.dir"), "src");
        List<Source> src = new ArrayList<>();
        try (var files = Files.walk(root)) {
            files.filter(p -> p.toString().endsWith(".java")).forEach(p -> {
                try {
                    String s = Files.readString(p, StandardCharsets.UTF_8);
                    if (s.contains("@Test") || s.contains("org.junit.Test")) return;
                    s = SourceScannerB.stripComments(SourceScannerA.removePackageImports(s));
                    String[] lines = Arrays.stream(s.split("\\R")).map(String::strip).filter(x -> !x.isEmpty()).toArray(String[]::new);
                    String normalized = s.replaceAll("[\\x00-\\x20]+", " ").trim();
                    src.add(new Source(root.relativize(p).toString(), normalized, lines));
                } catch (IOException ignored) {
                }
            });
        }
        src.sort(Comparator.comparing(Source::path));
        for (int i = 0; i < src.size(); i++) {
            List<String> copies = new ArrayList<>();
            for (int j = 0; j < src.size(); j++)
                if (i != j && (distanceBelowTen(src.get(i).text, src.get(j).text) || lineDistanceBelowTen(src.get(i).lines, src.get(j).lines)))
                    copies.add(src.get(j).path);
            if (!copies.isEmpty()) {
                System.out.println(src.get(i).path);
                for (String p : copies) System.out.println(p);
            }
        }
    }

    private static boolean lineDistanceBelowTen(String[] a, String[] b) {
        if (Math.abs(a.length - b.length) >= 10) return false;
        int[] prev = new int[b.length + 1], cur = new int[b.length + 1];
        for (int j = 0; j <= b.length; j++) prev[j] = j;
        for (int i = 1; i <= a.length; i++) {
            cur[0] = i;
            int row = cur[0];
            for (int j = 1; j <= b.length; j++) {
                cur[j] = Math.min(Math.min(prev[j] + 1, cur[j - 1] + 1), prev[j - 1] + (a[i - 1].equals(b[j - 1]) ? 0 : 1));
                row = Math.min(row, cur[j]);
            }
            if (row >= 10) return false;
            int[] t = prev;
            prev = cur;
            cur = t;
        }
        return prev[b.length] < 10;
    }

    private static boolean distanceBelowTen(String a, String b) {
        if (Math.abs(a.length() - b.length()) >= 10) return false;
        if (a.length() > b.length()) {
            String t = a;
            a = b;
            b = t;
        }
        int n = a.length(), m = b.length();
        int inf = 11;
        int[] prev = new int[m + 1], cur = new int[m + 1];
        for (int j = 0; j <= m; j++) prev[j] = j;
        for (int i = 1; i <= n; i++) {
            Arrays.fill(cur, inf);
            cur[0] = i;
            int from = Math.max(1, i - 9), to = Math.min(m, i + 9), row = cur[0];
            for (int j = from; j <= to; j++) {
                cur[j] = Math.min(Math.min(prev[j] + 1, cur[j - 1] + 1), prev[j - 1] + (a.charAt(i - 1) == b.charAt(j - 1) ? 0 : 1));
                row = Math.min(row, cur[j]);
            }
            if (row >= 10) return false;
            int[] t = prev;
            prev = cur;
            cur = t;
        }
        return prev[m] < 10;
    }
}
