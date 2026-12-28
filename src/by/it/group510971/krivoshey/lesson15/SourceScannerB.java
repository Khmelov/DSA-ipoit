package by.it.group510971.krivoshey.lesson15;

import java.io.IOException;
import java.util.Map;

//размеры исходных текстов без package, import, комментариев и пустых строк
public class SourceScannerB {

    public static void main(String[] args) throws IOException {
        Map<String, String> texts = SourceTexts.read();
        texts.replaceAll((path, text) -> prepare(text));
        SourceTexts.printSizes(texts);
    }

    private static String prepare(String text) {
        //комментарии удаляем первыми: после них строки package и import видны точно
        String code = SourceTexts.removePackageAndImports(SourceTexts.removeComments(text));
        StringBuilder out = new StringBuilder(code.length());
        for (String line : code.split("\n")) {
            if (!line.isBlank()) {
                out.append(line).append('\n');
            }
        }
        return out.toString().trim();
    }
}
