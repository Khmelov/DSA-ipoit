package by.it.group510971.krivoshey.lesson15;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.TreeSet;

//поиск копий: текстов, между которыми меньше 10 правок по Левенштейну
public class SourceScannerC {

    private static final int LIMIT = 10;

    public static void main(String[] args) throws IOException {
        Map<String, String> texts = SourceTexts.read();
        texts.replaceAll((path, text) -> prepare(text));
        StringBuilder out = new StringBuilder();
        findCopies(texts).forEach((path, copies) -> {
            out.append(path).append('\n');
            copies.forEach(copy -> out.append(copy).append('\n'));
        });
        System.out.print(out);
    }

    private static String prepare(String text) {
        String code = SourceTexts.removePackageAndImports(SourceTexts.removeComments(text));
        StringBuilder out = new StringBuilder(code.length());
        for (int i = 0; i < code.length(); i++) {
            char symbol = code.charAt(i);
            if (symbol >= 33) {
                out.append(symbol);
            } else if (out.length() > 0 && out.charAt(out.length() - 1) != ' ') {
                out.append(' ');        //вся последовательность превращается в один пробел
            }
        }
        return out.toString().trim();
    }

    //путь -> пути всех копий, и те и другие по алфавиту
    private static Map<String, TreeSet<String>> findCopies(Map<String, String> texts) {
        //расстояние не меньше разницы длин, поэтому упорядочим тексты по длине
        //и будем сравнивать только близкие по длине
        List<Map.Entry<String, String>> sorted = new ArrayList<>(texts.entrySet());
        sorted.sort(Comparator.comparingInt(entry -> entry.getValue().length()));
        Map<String, TreeSet<String>> copies = new TreeMap<>();
        for (int i = 0; i < sorted.size(); i++) {
            String path = sorted.get(i).getKey();
            String text = sorted.get(i).getValue();
            for (int j = i + 1; j < sorted.size(); j++) {
                String otherPath = sorted.get(j).getKey();
                String otherText = sorted.get(j).getValue();
                if (otherText.length() - text.length() >= LIMIT) {
                    break;
                }
                if (isCopy(text, otherText)) {
                    copies.computeIfAbsent(path, key -> new TreeSet<>()).add(otherPath);
                    copies.computeIfAbsent(otherPath, key -> new TreeSet<>()).add(path);
                }
            }
        }
        return copies;
    }

    //проверяет, что расстояние Левенштейна меньше LIMIT.
    //клетки дальше LIMIT-1 от диагонали заведомо не меньше LIMIT, поэтому считаем только узкую
    //полосу: O(LIMIT * n) вместо O(n^2). Если вся строка таблицы достигла LIMIT, ответ уже ясен
    static boolean isCopy(String one, String two) {
        if (one.equals(two)) {
            return true;
        }
        if (Math.abs(one.length() - two.length()) >= LIMIT) {
            return false;
        }
        int[] previous = new int[two.length() + 1];
        int[] current = new int[two.length() + 1];
        for (int j = 0; j <= two.length(); j++) {
            previous[j] = Math.min(j, LIMIT);
        }
        for (int i = 1; i <= one.length(); i++) {
            int from = Math.max(1, i - LIMIT + 1);
            int to = Math.min(two.length(), i + LIMIT - 1);
            current[from - 1] = from == 1 ? Math.min(i, LIMIT) : LIMIT;
            int best = current[from - 1];
            for (int j = from; j <= to; j++) {
                int replace = previous[j - 1]
                              + (one.charAt(i - 1) == two.charAt(j - 1) ? 0 : 1);
                int other = Math.min(current[j - 1], previous[j]) + 1;
                current[j] = Math.min(LIMIT, Math.min(replace, other));
                best = Math.min(best, current[j]);
            }
            if (to < two.length()) {
                current[to + 1] = LIMIT;        //граница полосы для следующей строки
            }
            if (best >= LIMIT) {
                return false;
            }
            int[] temp = previous;
            previous = current;
            current = temp;
        }
        return previous[two.length()] < LIMIT;
    }
}
