package ru.sut.obfuscator;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import ru.sut.obfuscator.cli.CommandLineOptions;

import javax.tools.JavaCompiler;
import javax.tools.ToolProvider;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Сквозные тесты: обфусцированный код компилируется и выводит то же, что исходный.
 */
class ObfuscatorTest {

    @TempDir
    Path workDir;

    /**
     * Проверяет примеры из каталога examples.
     *
     * @param sourceDir каталог примера
     * @param mainClass главный класс до обфускации
     * @throws Exception при ошибке компиляции или запуска
     */
    @ParameterizedTest
    @CsvSource({
            "examples/calculator, Calculator",
            "examples/library/src, library.Main",
            "examples/shapes/src, shapes.App"
    })
    void obfuscatedProgramBehavesTheSame(String sourceDir, String mainClass) throws Exception {
        Path source = Path.of(sourceDir);
        Path output = workDir.resolve("out");
        String expected = compileAndRun(javaFiles(source), workDir.resolve("orig"), mainClass);

        ObfuscationResult result = new Obfuscator().run(
                new CommandLineOptions(List.of(source), output, false, false));

        String newMain = renamedMainClass(mainClass, result);
        assertFalse(newMain.equals(mainClass), "главный класс должен быть переименован");
        assertTrue(Files.exists(output.resolve(newMain.replace('.', '/') + ".java")));
        String actual = compileAndRun(javaFiles(output), workDir.resolve("obf"), newMain);
        assertEquals(expected, actual);
    }

    /**
     * Несуществующий файл — понятная ошибка.
     */
    @Test
    void failsOnMissingFile() {
        CommandLineOptions options = new CommandLineOptions(
                List.of(workDir.resolve("Nope.java")), workDir.resolve("out"), false, false);
        assertThrows(ObfuscationException.class, () -> new Obfuscator().run(options));
    }

    /**
     * Синтаксическая ошибка во входном файле — понятная ошибка.
     *
     * @throws IOException при ошибке подготовки файла
     */
    @Test
    void failsOnSyntaxError() throws IOException {
        Path broken = workDir.resolve("Broken.java");
        Files.writeString(broken, "public class Broken { void f( }");
        CommandLineOptions options = new CommandLineOptions(
                List.of(broken), workDir.resolve("out"), false, false);
        assertThrows(ObfuscationException.class, () -> new Obfuscator().run(options));
    }

    /**
     * Файл не с расширением .java — ошибка.
     *
     * @throws IOException при ошибке подготовки файла
     */
    @Test
    void failsOnNonJavaFile() throws IOException {
        Path text = Files.writeString(workDir.resolve("notes.txt"), "text");
        CommandLineOptions options = new CommandLineOptions(
                List.of(text), workDir.resolve("out"), false, false);
        assertThrows(ObfuscationException.class, () -> new Obfuscator().run(options));
    }

    /**
     * Возвращает полное имя главного класса после обфускации.
     *
     * @param mainClass исходное полное имя
     * @param result    итог обфускации
     * @return новое полное имя
     */
    private String renamedMainClass(String mainClass, ObfuscationResult result) {
        int dot = mainClass.lastIndexOf('.');
        String simple = mainClass.substring(dot + 1);
        return mainClass.substring(0, dot + 1) + result.getMapping().type(simple).orElse(simple);
    }

    /**
     * Находит все .java файлы в каталоге.
     *
     * @param directory каталог
     * @return список файлов
     * @throws IOException при ошибке чтения
     */
    private List<Path> javaFiles(Path directory) throws IOException {
        try (Stream<Path> paths = Files.walk(directory)) {
            return paths.filter(p -> p.toString().endsWith(".java")).collect(Collectors.toList());
        }
    }

    /**
     * Компилирует файлы и запускает главный класс в отдельном процессе.
     *
     * @param files     исходные файлы
     * @param classes   каталог для .class файлов
     * @param mainClass главный класс
     * @return вывод программы
     * @throws Exception при ошибке компиляции или запуска
     */
    private String compileAndRun(List<Path> files, Path classes, String mainClass) throws Exception {
        JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
        List<String> args = new ArrayList<>(List.of("-encoding", "UTF-8", "-d", classes.toString()));
        files.forEach(file -> args.add(file.toString()));
        assertEquals(0, compiler.run(null, null, null, args.toArray(new String[0])), "ошибка компиляции");
        String java = Path.of(System.getProperty("java.home"), "bin", "java").toString();
        Process process = new ProcessBuilder(java, "-Dstdout.encoding=UTF-8", "-cp", classes.toString(), mainClass)
                .redirectErrorStream(true).start();
        String output = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        assertEquals(0, process.waitFor(), output);
        return output.lines().filter(line -> !line.startsWith("Picked up")).collect(Collectors.joining("\n"));
    }
}
