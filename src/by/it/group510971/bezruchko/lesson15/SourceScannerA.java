package by.it.group510971.bezruchko.lesson15;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class SourceScannerA {

    private static class Entry {
        final long size;
        final String path;

        Entry(long size, String path) {
            this.size = size;
            this.path = path;
        }
    }

    public static void main(String[] args) {
        String src = System.getProperty("user.dir")
                + File.separator + "src" + File.separator;
        Path srcPath = Path.of(src);

        List<Entry> entries = new ArrayList<>();

        try (var stream = Files.walk(srcPath)) {
            stream
                    .filter(p -> p.toString().endsWith(".java"))
                    .forEach(p -> processFile(p, srcPath, entries));
        } catch (IOException e) {
            e.printStackTrace();
        }

        entries.sort(Comparator
                .comparingLong((Entry e) -> e.size)
                .thenComparing(e -> e.path));

        for (Entry e : entries) {
            System.out.println(e.size + " " + e.path);
        }
    }

    private static void processFile(Path file, Path srcPath, List<Entry> entries) {
        try {
            byte[] bytes = Files.readAllBytes(file);

            // ISO_8859_1 отображает каждый байт в один символ (0..255 → U+0000..U+00FF)
            // и никогда не выбрасывает MalformedInputException.
            // Длина полученной строки = количеству байт в исходном файле.
            String text = new String(bytes, StandardCharsets.ISO_8859_1);

            // Проверка на тестовый файл.
            // Строки собираются конкатенацией, чтобы этот файл сам себя не отфильтровал
            // (иначе он содержал бы "@Test" в исходнике буквально).
            String atTest = "@" + "Test";
            String junitTest = "org.junit." + "Test";
            if (text.contains(atTest) || text.contains(junitTest)) {
                return;
            }

            String processed = process(text);

            // 1 char в ISO_8859_1 = 1 байт исходника, поэтому length() == размер в байтах
            long size = processed.length();
            String path = srcPath.relativize(file).toString();

            entries.add(new Entry(size, path));
        } catch (IOException e) {
            // Файлы, которые не удалось прочитать, игнорируем
        }
    }

    private static String process(String text) {
        String[] lines = text.split("\n", -1);
        StringBuilder sb = new StringBuilder();

        for (String line : lines) {
            if (isPackageOrImport(line)) {
                continue;
            }
            if (sb.length() > 0) {
                sb.append('\n');
            }
            sb.append(line);
        }

        String result = sb.toString();

        int start = 0;
        int end = result.length();

        // Удаляем символы с кодом < 33 в начале и конце
        while (start < end && result.charAt(start) < 33) {
            start++;
        }
        while (end > start && result.charAt(end - 1) < 33) {
            end--;
        }

        return result.substring(start, end);
    }

    private static boolean isPackageOrImport(String line) {
        int i = 0;
        while (i < line.length() && line.charAt(i) < 33) {
            i++;
        }
        if (i >= line.length()) {
            return false;
        }

        String rest = line.substring(i);

        if (rest.startsWith("package")
                && (rest.length() == 7 || rest.charAt(7) < 33 || rest.charAt(7) == ';')) {
            return true;
        }
        if (rest.startsWith("import")
                && (rest.length() == 6 || rest.charAt(6) < 33 || rest.charAt(6) == ';')) {
            return true;
        }

        return false;
    }
}