package by.it.group510971.krivoshey.lesson15;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;
import java.util.stream.Stream;

//общие операции с исходными текстами для SourceScannerA, SourceScannerB и SourceScannerC.
//файлы только читаются, на диске ничего не меняется
class SourceTexts {

    private SourceTexts() {
    }

    //читает из src все файлы *.java, кроме тестов: путь относительно src -> текст
    static Map<String, String> read() throws IOException {
        Path src = Path.of(System.getProperty("user.dir"), "src");
        List<Path> paths;
        try (Stream<Path> walk = Files.walk(src)) {
            paths = walk.filter(path -> path.toString().endsWith(".java"))
                    .collect(Collectors.toList());
        }
        Map<String, String> texts = new TreeMap<>();
        for (Path path : paths) {
            String text = readText(path);
            if (!text.contains("@Test") && !text.contains("org.junit.Test")) {
                texts.put(src.relativize(path).toString(), text);
            }
        }
        return texts;
    }

    //Files.readString выбрасывает MalformedInputException, если файл записан не в UTF-8.
    //этот декодер пропускает неверные байты и читает остальной текст
    private static String readText(Path path) throws IOException {
        return StandardCharsets.UTF_8.newDecoder()
                .onMalformedInput(CodingErrorAction.IGNORE)
                .onUnmappableCharacter(CodingErrorAction.IGNORE)
                .decode(ByteBuffer.wrap(Files.readAllBytes(path)))
                .toString();
    }

    //удаляет строки package и import за один проход, т.е. за O(n)
    static String removePackageAndImports(String text) {
        StringBuilder out = new StringBuilder(text.length());
        int start = 0;
        while (start < text.length()) {
            int end = text.indexOf('\n', start);
            end = end < 0 ? text.length() : end + 1;
            int word = start;
            while (word < end && text.charAt(word) < 33) {
                word++;
            }
            if (!text.startsWith("package ", word) && !text.startsWith("import ", word)) {
                out.append(text, start, end);
            }
            start = end;
        }
        return out.toString();
    }

    //удаляет комментарии за один проход. Знаки // и /* внутри строк,
    //символов и текстовых блоков комментариями не считаются
    static String removeComments(String text) {
        StringBuilder out = new StringBuilder(text.length());
        int i = 0;
        while (i < text.length()) {
            int end;
            if (text.startsWith("//", i)) {
                while (i < text.length() && text.charAt(i) != '\n' && text.charAt(i) != '\r') {
                    i++;                                //перевод строки оставляем
                }
            } else if (text.startsWith("/*", i)) {
                end = text.indexOf("*/", i + 2);
                i = end < 0 ? text.length() : end + 2;
            } else {
                char symbol = text.charAt(i);
                if (text.startsWith("\"\"\"", i)) {
                    end = endOfLiteral(text, i + 3, "\"\"\"");
                } else if (symbol == '"' || symbol == '\'') {
                    end = endOfLiteral(text, i + 1, String.valueOf(symbol));
                } else {
                    end = i + 1;
                }
                out.append(text, i, end);
                i = end;
            }
        }
        return out.toString();
    }

    //позиция сразу после закрывающей кавычки
    private static int endOfLiteral(String text, int i, String quote) {
        while (i < text.length() && !text.startsWith(quote, i)) {
            if (quote.length() == 1 && text.charAt(i) == '\n') {
                return i;       //незакрытая кавычка: дальше строки не идем
            }
            i += text.charAt(i) == '\\' ? 2 : 1;        //символ после \ кавычкой не считается
        }
        return Math.min(i + quote.length(), text.length());
    }

    //выводит размер в байтах и путь, сначала меньшие файлы, при равенстве - по алфавиту
    static void printSizes(Map<String, String> texts) {
        Map<String, Integer> sizes = new TreeMap<>();
        texts.forEach((path, text) -> sizes.put(path, text.getBytes(StandardCharsets.UTF_8).length));
        StringBuilder out = new StringBuilder();
        sizes.entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().thenComparing(Map.Entry.comparingByKey()))
                .forEach(entry -> out.append(entry.getValue()).append(' ').append(entry.getKey()).append('\n'));
        System.out.print(out);
    }
}
