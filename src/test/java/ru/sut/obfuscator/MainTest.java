package ru.sut.obfuscator;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Тесты кодов завершения консольного приложения.
 */
class MainTest {

    @TempDir
    Path workDir;

    /**
     * Справка — успешное завершение.
     */
    @Test
    void helpReturnsOk() {
        assertEquals(Main.EXIT_OK, Main.run(new String[]{"-h"}));
    }

    /**
     * Без аргументов — ошибка использования.
     */
    @Test
    void noArgumentsReturnsUsageError() {
        assertEquals(Main.EXIT_USAGE, Main.run(new String[]{}));
    }

    /**
     * Несуществующий файл — ошибка обработки, без аварийного завершения.
     */
    @Test
    void missingFileReturnsFailure() {
        String missing = workDir.resolve("Missing.java").toString();
        assertEquals(Main.EXIT_FAILURE, Main.run(new String[]{"-o", workDir.toString(), missing}));
    }

    /**
     * Успешная обфускация примера.
     */
    @Test
    void obfuscatesExample() {
        String output = workDir.resolve("out").toString();
        assertEquals(Main.EXIT_OK, Main.run(new String[]{"-o", output, "examples/calculator/Calculator.java"}));
    }
}
