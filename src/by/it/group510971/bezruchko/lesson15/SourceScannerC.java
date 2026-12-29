package by.it.group510971.bezruchko.lesson15;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class SourceScannerC {

    private static final int THRESHOLD = 200;

    private static class FileData {
        final String path;
        final String content;

        FileData(String path, String content) {
            this.path = path;
            this.content = content;
        }
    }

    public static void main(String[] args) {
        String src = System.getProperty("user.dir")
                + File.separator + "src" + File.separator;
        Path srcPath = Path.of(src);

        List<FileData> files = new ArrayList<>();

        try (var stream = Files.walk(srcPath)) {
            stream
                    .filter(p -> p.toString().endsWith(".java"))
                    .forEach(p -> loadFile(p, srcPath, files));
        } catch (IOException e) {
            e.printStackTrace();
        }

        int n = files.size();

        Integer[] byLen = new Integer[n];
        for (int i = 0; i < n; i++) byLen[i] = i;
        Arrays.sort(byLen, Comparator.comparingInt(i -> files.get(i).content.length()));

        boolean[][] copyOf = new boolean[n][n];

        for (int ai = 0; ai < n; ai++) {
            int i = byLen[ai];
            String ci = files.get(i).content;
            int lenI = ci.length();

            for (int aj = ai + 1; aj < n; aj++) {
                int j = byLen[aj];
                String cj = files.get(j).content;

                if (cj.length() - lenI >= THRESHOLD) break;

                boolean similar;
                if (ci.equals(cj)) {
                    similar = true;
                } else {
                    similar = isCopy(ci, cj, THRESHOLD);
                }

                if (similar) {
                    copyOf[i][j] = true;
                    copyOf[j][i] = true;
                }
            }
        }

        Integer[] byPath = new Integer[n];
        for (int i = 0; i < n; i++) byPath[i] = i;
        Arrays.sort(byPath, Comparator.comparing(i -> files.get(i).path));

        StringBuilder sb = new StringBuilder();

        for (int idx : byPath) {
            List<String> copies = new ArrayList<>();
            for (int j = 0; j < n; j++) {
                if (copyOf[idx][j]) {
                    copies.add(files.get(j).path);
                }
            }

            if (!copies.isEmpty()) {
                Collections.sort(copies);
                sb.append(files.get(idx).path).append('\n');
                for (String copy : copies) {
                    sb.append(copy).append('\n');
                }
            }
        }

        System.out.print(sb.toString());
    }

    private static void loadFile(Path file, Path srcPath, List<FileData> files) {
        try {
            byte[] bytes = Files.readAllBytes(file);
            String text = new String(bytes, StandardCharsets.UTF_8);

            String atTest = "@" + "Test";
            String junitTest = "org.junit." + "Test";
            if (text.contains(atTest) || text.contains(junitTest)) {
                return;
            }

            String processed = process(text);
            files.add(new FileData(srcPath.relativize(file).toString(), processed));
        } catch (IOException e) {
            // skip
        }
    }

    private static String process(String text) {
        String[] lines = text.split("\n", -1);
        StringBuilder sb = new StringBuilder(text.length());
        boolean first = true;
        for (String line : lines) {
            if (isPackageOrImport(line)) continue;
            if (!first) sb.append('\n');
            sb.append(line);
            first = false;
        }

        String noComments = removeComments(sb.toString());

        StringBuilder result = new StringBuilder(noComments.length());
        boolean inSpace = false;
        for (int i = 0; i < noComments.length(); i++) {
            char c = noComments.charAt(i);
            if (c < 33) {
                if (!inSpace) {
                    result.append(' ');
                    inSpace = true;
                }
            } else {
                result.append(c);
                inSpace = false;
            }
        }

        return result.toString().trim();
    }

    private static boolean isPackageOrImport(String line) {
        int i = 0;
        while (i < line.length() && line.charAt(i) < 33) i++;
        if (i >= line.length()) return false;
        return matchesKeyword(line, i, "package") || matchesKeyword(line, i, "import");
    }

    private static boolean matchesKeyword(String line, int start, String keyword) {
        if (!line.startsWith(keyword, start)) return false;
        int end = start + keyword.length();
        if (end >= line.length()) return true;
        char next = line.charAt(end);
        return next < 33 || next == ';';
    }

    private static String removeComments(String s) {
        int n = s.length();
        StringBuilder sb = new StringBuilder(n);
        int i = 0;

        while (i < n) {
            char c = s.charAt(i);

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

            if (c == '/' && i + 1 < n && s.charAt(i + 1) == '/') {
                i += 2;
                while (i < n && s.charAt(i) != '\n' && s.charAt(i) != '\r') i++;
                continue;
            }

            if (c == '/' && i + 1 < n && s.charAt(i + 1) == '*') {
                i += 2;
                while (i + 1 < n && !(s.charAt(i) == '*' && s.charAt(i + 1) == '/')) i++;
                i += 2;
                continue;
            }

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

    private static boolean isCopy(String a, String b, int k) {
        int m = a.length();
        int n = b.length();

        if (Math.abs(m - n) >= k) return false;

        int[] prev = new int[n + 1];
        int[] curr = new int[n + 1];

        for (int j = 0; j <= n; j++) {
            prev[j] = (j < k) ? j : k;
        }

        for (int i = 1; i <= m; i++) {
            int jmin = Math.max(1, i - k);
            int jmax = Math.min(n, i + k);

            curr[0] = (i < k) ? i : k;

            for (int j = 1; j < jmin; j++) curr[j] = k;

            int rowMin = curr[0];
            char ca = a.charAt(i - 1);

            for (int j = jmin; j <= jmax; j++) {
                int cost = (ca == b.charAt(j - 1)) ? 0 : 1;

                int del = prev[j] + 1;
                int ins = curr[j - 1] + 1;
                int sub = prev[j - 1] + cost;

                int val = Math.min(Math.min(del, ins), sub);
                curr[j] = val;
                if (val < rowMin) rowMin = val;
            }

            for (int j = jmax + 1; j <= n; j++) curr[j] = k;

            if (rowMin >= k) return false;

            int[] tmp = prev;
            prev = curr;
            curr = tmp;
        }

        return prev[n] < k;
    }
}