package by.it.group510971.krivoshey.lesson15;

import java.io.IOException;
import java.util.Map;

//размеры исходных текстов без package и import
public class SourceScannerA {

    public static void main(String[] args) throws IOException {
        Map<String, String> texts = SourceTexts.read();
        //trim() удаляет в начале и конце все символы с кодом меньше 33
        texts.replaceAll((path, text) -> SourceTexts.removePackageAndImports(text).trim());
        SourceTexts.printSizes(texts);
    }
}
