package by.it.group510971.zimatskij.lesson15;

import java.io.*;
import java.nio.charset.*;
import java.nio.file.*;
import java.util.*;

public class SourceScannerA {
  static Map<String, String> read(int mode) throws IOException {
    Path root = Path.of("src");
    Map<String, String> result = new TreeMap<>();
    try (var walk = Files.walk(root)) {
      for (Path p : walk.filter(x -> x.toString().endsWith(".java")).toList()) {
        try {
          String s = Files.readString(p);
          if (s.contains("@Test") || s.contains("org.junit.Test")) continue;
          if (mode != 0) s = comments(s);
          StringBuilder cleaned = new StringBuilder();
          for (String line : s.split("\n", -1)) {
            String t = line.stripLeading();
            if (t.startsWith("package ") || t.startsWith("import ") || mode == 1 && t.isBlank())
              continue;
            cleaned.append(line).append('\n');
          }
          String text = cleaned.toString().trim();
          if (mode == 2) text = text.replaceAll("[\\x00-\\x20]+", " ");
          result.put(root.relativize(p).toString(), text);
        } catch (MalformedInputException ignored) {
          /* Файл не в UTF-8. */
        }
      }
    }
    return result;
  }

  // Пропускаем комментарии, сохраняя литералы и экранированные символы.
  private static String comments(String s) {
    StringBuilder b = new StringBuilder();
    char quote = 0;
    for (int i = 0; i < s.length(); i++) {
      char c = s.charAt(i), next = i + 1 < s.length() ? s.charAt(i + 1) : 0;
      if (quote != 0) {
        b.append(c);
        if (c == '\\' && next != 0) b.append(s.charAt(++i));
        else if (c == quote) quote = 0;
      } else if (c == '/' && next == '/') {
        while (i + 1 < s.length() && s.charAt(i + 1) != '\n' && s.charAt(i + 1) != '\r') i++;
      } else if (c == '/' && next == '*') {
        int j = s.indexOf("*/", i + 2);
        if (j < 0) break;
        i = j + 1;
      } else {
        if (c == '"' || c == '\'') quote = c;
        b.append(c);
      }
    }
    return b.toString();
  }

  static void sizes(int mode) throws IOException {
    record FileSize(String path, int size) {}
    List<FileSize> files = new ArrayList<>();
    read(mode)
        .forEach((p, s) -> files.add(new FileSize(p, s.getBytes(StandardCharsets.UTF_8).length)));
    files.sort(Comparator.comparingInt(FileSize::size).thenComparing(FileSize::path));
    for (var f : files) System.out.println(f.size + " " + f.path);
  }

  public static void main(String[] args) throws IOException {
    sizes(0);
  }
}
