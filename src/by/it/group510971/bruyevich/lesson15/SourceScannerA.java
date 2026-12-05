package by.it.group510971.bruyevich.lesson15;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

public class SourceScannerA {
    record Entry(int size, String path) {
    }

    public static void main(String[] args) throws IOException {
        Path root = Path.of(System.getProperty("user.dir"), "src");
        List<Entry> entries = new ArrayList<>();
        try (var files = Files.walk(root)) {
            files.filter(p -> p.toString().endsWith(".java")).forEach(p -> {
                try {
                    String s = read(p);
                    if (s.contains("@Test") || s.contains("org.junit.Test")) return;
                    s = removePackageImports(s);
                    s = trimControls(s);
                    entries.add(new Entry(s.getBytes(StandardCharsets.UTF_8).length, root.relativize(p).toString()));
                } catch (IOException ignored) {
                }
            });
        }
        entries.sort(Comparator.comparingInt(Entry::size).thenComparing(Entry::path));
        for (Entry e : entries) System.out.println(e.size + " " + e.path);
    }

    static String read(Path p) throws IOException {
        return Files.readString(p, StandardCharsets.UTF_8);
    }

    static String removePackageImports(String s) {
        StringBuilder out = new StringBuilder();
        for (String line : s.split("\\R", -1)) {
            String t = line.stripLeading();
            if (t.startsWith("package ") || t.startsWith("import ")) continue;
            out.append(line).append('\n');
        }
        return out.toString();
    }

    static String trimControls(String s) {
        int a = 0, b = s.length();
        while (a < b && s.charAt(a) < 33) a++;
        while (b > a && s.charAt(b - 1) < 33) b--;
        return s.substring(a, b);
    }
}
