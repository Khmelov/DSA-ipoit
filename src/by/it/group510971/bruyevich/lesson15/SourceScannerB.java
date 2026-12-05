package by.it.group510971.bruyevich.lesson15;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

public class SourceScannerB {
    record Entry(int size, String path) {
    }

    public static void main(String[] args) throws IOException {
        Path root = Path.of(System.getProperty("user.dir"), "src");
        List<Entry> entries = new ArrayList<>();
        try (var files = Files.walk(root)) {
            files.filter(p -> p.toString().endsWith(".java")).forEach(p -> {
                try {
                    String s = Files.readString(p, StandardCharsets.UTF_8);
                    if (s.contains("@Test") || s.contains("org.junit.Test")) return;
                    s = SourceScannerA.removePackageImports(s);
                    s = stripComments(s);
                    StringBuilder clean = new StringBuilder();
                    for (String line : s.split("\\R")) if (!line.isBlank()) clean.append(line.strip()).append('\n');
                    s = SourceScannerA.trimControls(clean.toString());
                    entries.add(new Entry(s.getBytes(StandardCharsets.UTF_8).length, root.relativize(p).toString()));
                } catch (IOException ignored) {
                }
            });
        }
        entries.sort(Comparator.comparingInt(Entry::size).thenComparing(Entry::path));
        for (Entry e : entries) System.out.println(e.size + " " + e.path);
    }

    static String stripComments(String s) {
        StringBuilder out = new StringBuilder(s.length());
        int state = 0;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i), n = i + 1 < s.length() ? s.charAt(i + 1) : 0;
            if (state == 0) {
                if (c == '/' && n == '/') {
                    state = 1;
                    i++;
                } else if (c == '/' && n == '*') {
                    state = 2;
                    i++;
                } else {
                    out.append(c);
                    if (c == '\"') state = 3;
                    else if (c == '\'') state = 4;
                }
            } else if (state == 1) {
                if (c == '\n') {
                    out.append(c);
                    state = 0;
                }
            } else if (state == 2) {
                if (c == '*' && n == '/') {
                    state = 0;
                    i++;
                } else if (c == '\n') out.append(c);
            } else {
                out.append(c);
                if (c == '\\' && i + 1 < s.length()) out.append(s.charAt(++i));
                else if ((state == 3 && c == '\"') || (state == 4 && c == '\'')) state = 0;
            }
        }
        return out.toString();
    }
}
