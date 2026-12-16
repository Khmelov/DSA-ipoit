package by.it.group510971.stryhelski.lesson15;

import java.io.*;
import java.nio.charset.*;
import java.nio.file.*;
import java.util.*;

public class SourceScannerA {

    record Source(String path, String text) {}

    static List<Source> read(Path root, int mode) throws IOException {
        List<Source> sources = new ArrayList<>();
        try (var files = Files.walk(root)) {
            for (Path file :
                    files.filter(p -> p.toString().endsWith(".java") && Files.isRegularFile(p))
                            .toList()) {
                String text;
                try {
                    text = Files.readString(file);
                } catch (MalformedInputException ex) {
                    continue;
                }
                if (text.contains("@Test") || text.contains("org.junit.Test")) continue;
                text = clean(text, mode > 1).trim();
                if (mode == 2) text = text.replaceAll("(?m)^[\\t ]*\\R", "");
                if (mode == 3) text = text.replaceAll("[\\x00-\\x20]+", " ");
                sources.add(new Source(root.relativize(file).toString(), text));
            }
        }
        return sources;
    }

    private static String clean(String s, boolean strip) {
        StringBuilder out = new StringBuilder();
        int i = 0;
        boolean header = true;
        while (i < s.length()) {
            int start = i;
            char c = s.charAt(i++);
            if (s.startsWith("//", start) || s.startsWith("/*", start)) {
                if (s.charAt(i) == '/') {
                    while (i < s.length() && s.charAt(i) != '\n' && s.charAt(i) != '\r') i++;
                } else {
                    int end = s.indexOf("*/", i + 1);
                    i = end < 0 ? s.length() : end + 2;
                }
                if (!strip) out.append(s, start, i);
                continue;
            }
            if (header && (s.startsWith("package", start) || s.startsWith("import", start))) {
                int end = s.indexOf(';', start);
                if (end >= 0) {
                    i = end + 1;
                    while (i < s.length() && (s.charAt(i) == ' ' || s.charAt(i) == '\t')) i++;
                    if (i < s.length() && s.charAt(i) == '\r') i++;
                    if (i < s.length() && s.charAt(i) == '\n') i++;
                    continue;
                }
            }
            if (c > 32) header = false;
            // В литералах знаки комментариев являются частью текста.
            if (c == '"' || c == '\'') {
                boolean block = s.startsWith("\"\"\"", start);
                if (block) i += 2;
                while (i < s.length()) {
                    if (s.charAt(i) == '\\') {
                        i = Math.min(s.length(), i + 2);
                        continue;
                    }
                    if (block ? s.startsWith("\"\"\"", i) : s.charAt(i) == c) {
                        i += block ? 3 : 1;
                        break;
                    }
                    i++;
                }
            }
            out.append(s, start, i);
        }
        return out.toString();
    }

    static void printSizes(int mode) throws IOException {
        record Size(String path, int bytes) {}
        read(Path.of("src"), mode).stream()
                .map(s -> new Size(s.path, s.text.getBytes(StandardCharsets.UTF_8).length))
                .sorted(Comparator.comparingInt(Size::bytes).thenComparing(Size::path))
                .forEach(s -> System.out.println(s.bytes + " " + s.path));
    }

    public static void main(String[] args) throws IOException {
        printSizes(1);
    }
}
