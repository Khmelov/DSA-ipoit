package by.it.group510971.petuk.lesson15;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

public class SourceScannerA {

    public static void main(String[] args) throws IOException {
        String src = System.getProperty("user.dir")
                + File.separator + "src" + File.separator;
        Path root = Path.of(src);

        List<Path> files = new ArrayList<>();
        try (Stream<Path> walk = Files.walk(root)) {
            walk.filter(p -> p.toString().endsWith(".java"))
                    .forEach(p -> {
                        try {
                            String s = new String(Files.readAllBytes(p), StandardCharsets.UTF_8);
                            if (!s.contains("@Test") && !s.contains("org.junit.Test")) {
                                files.add(p);
                            }
                        } catch (IOException e) {
                        }
                    });
        }

        List<String[]> results = new ArrayList<>();
        for (Path p : files) {
            String s = new String(Files.readAllBytes(p), StandardCharsets.UTF_8);
            s = removePackageAndImports(s);
            s = trimControl(s);

            int size = s.getBytes(StandardCharsets.UTF_8).length;
            String rel = root.relativize(p).toString(); // БЕЗ замены разделителя!
            results.add(new String[]{String.valueOf(size), rel});
        }

        results.sort((a, b) -> {
            int cmp = Integer.compare(Integer.parseInt(a[0]), Integer.parseInt(b[0]));
            return cmp != 0 ? cmp : a[1].compareTo(b[1]);
        });

        for (String[] r : results) {
            System.out.println(r[0] + " " + r[1]);
        }
    }

    private static String removePackageAndImports(String s) {
        StringBuilder sb = new StringBuilder(s.length());
        int i = 0, n = s.length();
        while (i < n) {
            int lineStart = i;
            while (i < n && s.charAt(i) != '\n') i++;
            int lineEnd = i;
            if (i < n) i++;

            String line = s.substring(lineStart, lineEnd);
            String trimmed = line.trim();
            if (trimmed.startsWith("package ") || trimmed.startsWith("import ")) {
                continue;
            }
            sb.append(line);
            if (lineEnd < n) sb.append('\n');
        }
        return sb.toString();
    }

    private static String trimControl(String s) {
        int start = 0, end = s.length();
        while (start < end && s.charAt(start) < 33) start++;
        while (end > start && s.charAt(end - 1) < 33) end--;
        return s.substring(start, end);
    }
}