package by.it.group510972.gorodetskiy.lesson15;

import java.io.IOException;
import java.nio.charset.MalformedInputException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

final class SourceFiles {
    record Source(String path, String text) {}
    private record Size(String path, int bytes) {}

    static List<Source> read(boolean removeComments) throws IOException {
        Path root = Path.of(System.getProperty("user.dir"), "src");
        List<Source> sources = new ArrayList<>();
        try (var files = Files.walk(root)) {
            var paths = files.filter(path -> path.toString().endsWith(".java"))
                    .filter(Files::isRegularFile).iterator();
            while (paths.hasNext()) {
                Path path = paths.next();
                try {
                    String text = Files.readString(path, StandardCharsets.UTF_8);
                    if (text.contains("@" + "Test") || text.contains("org.junit." + "Test")) continue;
                    sources.add(new Source(root.relativize(path).toString(), withoutDirectives(text, removeComments)));
                } catch (MalformedInputException ignored) {
                    // Файл не в UTF-8.
                }
            }
        }
        return sources;
    }

    static void printSizes(boolean removeComments) throws IOException {
        List<Size> sizes = new ArrayList<>();
        for (Source source : read(removeComments)) {
            String text = source.text.trim();
            if (removeComments) text = withoutBlankLines(text);
            sizes.add(new Size(source.path, text.getBytes(StandardCharsets.UTF_8).length));
        }
        sizes.sort(Comparator.comparingInt(Size::bytes).thenComparing(Size::path));
        for (Size size : sizes) System.out.println(size.bytes + " " + size.path);
    }

    private static String withoutBlankLines(String text) {
        StringBuilder result = new StringBuilder(text.length());
        for (int start = 0; start < text.length();) {
            int end = start;
            boolean blank = true;
            while (end < text.length() && !lineBreak(text.charAt(end))) {
                if (text.charAt(end++) >= 33) blank = false;
            }
            if (end < text.length() && text.charAt(end++) == '\r'
                    && end < text.length() && text.charAt(end) == '\n') end++;
            if (!blank) result.append(text, start, end);
            start = end;
        }
        return result.toString();
    }

    private static boolean lineBreak(char c) { return c == '\r' || c == '\n'; }

    private static int commentEnd(String text, int start) {
        if (text.startsWith("//", start)) {
            int end = start + 2;
            while (end < text.length() && !lineBreak(text.charAt(end))) end++;
            return end;
        }
        if (text.startsWith("/*", start)) {
            int end = text.indexOf("*/", start + 2);
            return end < 0 ? text.length() : end + 2;
        }
        return start;
    }

    private static int literalEnd(String text, int start) {
        char quote = text.charAt(start);
        boolean block = text.startsWith("\"\"\"", start);
        int end = start + (block ? 3 : 1);
        while (end < text.length()) {
            char c = text.charAt(end++);
            if (c == '\\' && end < text.length()) end++;
            else if (!block && c == quote) return end;
            else if (block && c == '"' && text.startsWith("\"\"", end)) return end + 2;
        }
        return end;
    }

    private static int directiveEnd(String text, int index) {
        while (index < text.length()) {
            int end = commentEnd(text, index);
            if (end > index) index = end;
            else if (text.charAt(index++) == ';') break;
        }
        return index;
    }

    // shortcut: работаем с исходными символами; Unicode-экранирование токенов потребует полного лексера Java.
    static String withoutDirectives(String text, boolean removeComments) {
        StringBuilder result = new StringBuilder(text.length());
        int lineStart = 0;
        boolean blankLine = true;
        for (int i = 0; i < text.length();) {
            char c = text.charAt(i);
            int end = commentEnd(text, i);
            if (end > i) {
                if (removeComments) {
                    i = end;
                    continue;
                }
            } else if (c == '"' || c == '\'') {
                end = literalEnd(text, i);
            } else if (Character.isJavaIdentifierStart(text.codePointAt(i))) {
                end = i + Character.charCount(text.codePointAt(i));
                while (end < text.length() && Character.isJavaIdentifierPart(text.codePointAt(end))) {
                    end += Character.charCount(text.codePointAt(end));
                }
                int length = end - i;
                if ((length == 7 && text.startsWith("package", i)) || (length == 6 && text.startsWith("import", i))) {
                    int after = directiveEnd(text, end);
                    int lineEnd = after;
                    while (lineEnd < text.length() && !lineBreak(text.charAt(lineEnd)) && text.charAt(lineEnd) < 33) lineEnd++;
                    if (blankLine && (lineEnd == text.length() || lineBreak(text.charAt(lineEnd)))) {
                        result.setLength(lineStart);
                        if (lineEnd < text.length() && text.charAt(lineEnd++) == '\r'
                                && lineEnd < text.length() && text.charAt(lineEnd) == '\n') lineEnd++;
                        after = lineEnd;
                    }
                    i = after;
                    continue;
                }
            } else {
                end = i + 1;
            }
            while (i < end) {
                char next = text.charAt(i++);
                result.append(next);
                if (lineBreak(next)) {
                    lineStart = result.length();
                    blankLine = true;
                } else if (next >= 33) {
                    blankLine = false;
                }
            }
        }
        return result.toString();
    }

    static String singleLine(String text) {
        StringBuilder result = new StringBuilder(text.length());
        boolean separator = false;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c < 33) {
                separator = result.length() > 0;
            } else {
                if (separator) result.append(' ');
                result.append(c);
                separator = false;
            }
        }
        return result.toString();
    }
}
