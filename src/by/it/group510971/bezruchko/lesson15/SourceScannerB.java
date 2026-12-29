package by.it.group510971.bezruchko.lesson15;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class SourceScannerB {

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

            // Корректная обработка MalformedInputException:
            // new String(bytes, UTF_8) использует декодер с CodingErrorAction.REPLACE,
            // поэтому невалидные UTF-8 байты заменяются на U+FFFD,
            // а исключение MalformedInputException не бросается.
            // (Files.readAllLines, наоборот, мог бы бросить — там REPORT.)
            String text = new String(bytes, StandardCharsets.UTF_8);

            // Тестовые файлы не обрабатываем.
            // Строки склеиваем, чтобы этот файл сам себя не отфильтровал.
            String atTest = "@" + "Test";
            String junitTest = "org.junit." + "Test";
            if (text.contains(atTest) || text.contains(junitTest)) {
                return;
            }

            String processed = process(text);

            // Размер в байтах полученного текста — в UTF-8
            long size = processed.getBytes(StandardCharsets.UTF_8).length;
            String path = srcPath.relativize(file).toString();

            entries.add(new Entry(size, path));
        } catch (IOException e) {
            // Файлы, которые не удалось прочитать, игнорируем
        }
    }

    private static String process(String text) {
        // 1. Удаление комментариев — O(n)
        String noComments = removeComments(text);

        // 2. Удаление package и всех import — O(n)
        String[] lines = noComments.split("\n", -1);
        StringBuilder sb = new StringBuilder(noComments.length());
        boolean first = true;
        for (String line : lines) {
            if (isPackageOrImport(line)) {
                continue;
            }
            if (!first) {
                sb.append('\n');
            }
            sb.append(line);
            first = false;
        }

        // 3. Удаление символов с кодом < 33 в начале и конце текста
        String result = sb.toString();
        int start = 0;
        int end = result.length();
        while (start < end && result.charAt(start) < 33) {
            start++;
        }
        while (end > start && result.charAt(end - 1) < 33) {
            end--;
        }
        result = result.substring(start, end);

        // 4. Удаление пустых строк (строк, состоящих только из символов < 33)
        String[] finalLines = result.split("\n", -1);
        sb.setLength(0);
        first = true;
        for (String line : finalLines) {
            if (line.trim().isEmpty()) {
                continue;
            }
            if (!first) {
                sb.append('\n');
            }
            sb.append(line);
            first = false;
        }

        return sb.toString();
    }

    /**
     * Удаляет комментарии вида // ... и /* ... *\/ за один проход по тексту,
     * не затрагивая содержимое строковых и символьных литералов,
     * а также текстовых блоков ("""...""").
     */
    private static String removeComments(String s) {
        int n = s.length();
        StringBuilder sb = new StringBuilder(n);
        int i = 0;

        while (i < n) {
            char c = s.charAt(i);

            // Текстовый блок """ ... """
            if (c == '"' && i + 2 < n
                    && s.charAt(i + 1) == '"' && s.charAt(i + 2) == '"') {
                sb.append("\"\"\"");
                i += 3;
                while (i < n) {
                    char c2 = s.charAt(i);
                    if (c2 == '\\' && i + 1 < n) {
                        sb.append(c2).append(s.charAt(i + 1));
                        i += 2;
                    } else if (c2 == '"' && i + 2 < n
                            && s.charAt(i + 1) == '"' && s.charAt(i + 2) == '"') {
                        sb.append("\"\"\"");
                        i += 3;
                        break;
                    } else {
                        sb.append(c2);
                        i++;
                    }
                }
                continue;
            }

            // Строчный комментарий // ... до конца строки
            if (c == '/' && i + 1 < n && s.charAt(i + 1) == '/') {
                i += 2;
                while (i < n && s.charAt(i) != '\n' && s.charAt(i) != '\r') {
                    i++;
                }
                continue;
            }

            // Блочный комментарий /* ... */
            if (c == '/' && i + 1 < n && s.charAt(i + 1) == '*') {
                i += 2;
                while (i + 1 < n
                        && !(s.charAt(i) == '*' && s.charAt(i + 1) == '/')) {
                    i++;
                }
                i += 2; // пропускаем */
                continue;
            }

            // Строковый литерал "..." с escape-последовательностями
            if (c == '"') {
                sb.append(c);
                i++;
                while (i < n) {
                    char c2 = s.charAt(i);
                    sb.append(c2);
                    i++;
                    if (c2 == '\\' && i < n) {
                        sb.append(s.charAt(i));
                        i++;
                    } else if (c2 == '"') {
                        break;
                    }
                }
                continue;
            }

            // Символьный литерал '...' с escape-последовательностями
            if (c == '\'') {
                sb.append(c);
                i++;
                while (i < n) {
                    char c2 = s.charAt(i);
                    sb.append(c2);
                    i++;
                    if (c2 == '\\' && i < n) {
                        sb.append(s.charAt(i));
                        i++;
                    } else if (c2 == '\'') {
                        break;
                    }
                }
                continue;
            }

            sb.append(c);
            i++;
        }

        return sb.toString();
    }

    private static boolean isPackageOrImport(String line) {
        int i = 0;
        while (i < line.length() && line.charAt(i) < 33) {
            i++;
        }
        if (i >= line.length()) {
            return false;
        }
        return matchesKeyword(line, i, "package")
                || matchesKeyword(line, i, "import");
    }

    private static boolean matchesKeyword(String line, int start, String keyword) {
        if (!line.startsWith(keyword, start)) {
            return false;
        }
        int end = start + keyword.length();
        if (end >= line.length()) {
            return true;
        }
        char next = line.charAt(end);
        return next < 33 || next == ';';
    }
}