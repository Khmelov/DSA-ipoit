package by.it.group510971.stryhelski.lesson15;

import by.it.HomeWork;
import org.junit.Test;
import org.junit.Rule;
import org.junit.rules.TemporaryFolder;
import java.util.Map;
import java.util.Set;
import static org.junit.Assert.assertEquals;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

@SuppressWarnings("NewClassNamingConvention")
public class Test_Part2_Lesson15Test extends HomeWork {

    private static List<String> samples;

    @Test(timeout = 5000) //можно изменить под свою производительность
    public void testSourceScannerA() {
        HomeWork run = run("");
        for (String sample : lazyWalk()) {
            run.include(sample);
        }
    }

    @Test(timeout = 5000) //можно изменить под свою производительность
    public void testSourceScannerB() {
        HomeWork run = run("");
        for (String sample : lazyWalk()) {
            run.include(sample);
        }
    }


    @Rule
    public TemporaryFolder folder = new TemporaryFolder();

    @Test(timeout = 5000)
    public void testSourceScannerC() throws IOException {
        // Пара копий не зависит от того, какие работы есть в репозитории.
        Path root = folder.getRoot().toPath();
        String source = "class FiboA { int n; }";
        Files.writeString(root.resolve("FiboA.java"), "package a;\n" + source);
        Files.writeString(root.resolve("Copy.java"), "package b;\n/* пример */ " + source);
        Files.writeString(root.resolve("Other.java"), "class CompletelyDifferent {}");
        assertEquals(Map.of("FiboA.java", Set.of("Copy.java"), "Copy.java", Set.of("FiboA.java")),
                     SourceScannerC.copies(root));
        assertEquals(true, SourceScannerC.similar(source, source + "123456789"));
        assertEquals(false, SourceScannerC.similar(source, source + "1234567890"));
    }

    private static List<String> lazyWalk() {
        if (samples == null) {
            samples = new ArrayList<>();
            Path root = Path.of(System.getProperty("user.dir")
                                + File.separator + "src" + File.separator);
            try (var walk = Files.walk(root)) {
                walk.forEach(
                        p -> {
                            if (p.toString().endsWith(".java")) {
                                try {
                                    String s = Files.readString(p);
                                    if (!s.contains("@Test") && !s.contains("org.junit.Test")) {
                                        samples.add(root.relativize(p).toString());
                                    }
                                } catch (IOException e) {
                                    if (System.currentTimeMillis() < 0) {
                                        System.err.println(p);
                                    }
                                }
                            }
                        }
                );
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
        return samples;
    }

}