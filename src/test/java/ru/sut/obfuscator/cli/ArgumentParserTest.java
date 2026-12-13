package ru.sut.obfuscator.cli;

import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Тесты разбора аргументов командной строки.
 */
class ArgumentParserTest {

    private final ArgumentParser parser = new ArgumentParser();

    /**
     * Разбираются входные файлы, каталог результата и флаг комментариев.
     *
     * @throws UsageException не ожидается
     */
    @Test
    void parsesAllOptions() throws UsageException {
        CommandLineOptions options = parser.parse(new String[]{"-o", "out", "-k", "A.java", "B.java"});
        assertEquals(List.of(Path.of("A.java"), Path.of("B.java")), options.getInputs());
        assertEquals(Path.of("out"), options.getOutputDirectory());
        assertTrue(options.isKeepComments());
    }

    /**
     * Без входных файлов — ошибка.
     */
    @Test
    void failsWithoutInputs() {
        assertThrows(UsageException.class, () -> parser.parse(new String[]{}));
    }

    /**
     * Ключ -o без значения — ошибка.
     */
    @Test
    void failsWhenOutputMissing() {
        assertThrows(UsageException.class, () -> parser.parse(new String[]{"A.java", "-o"}));
    }

    /**
     * Неизвестный ключ — ошибка.
     */
    @Test
    void failsOnUnknownOption() {
        assertThrows(UsageException.class, () -> parser.parse(new String[]{"--fast", "A.java"}));
    }

    /**
     * Запрос справки.
     *
     * @throws UsageException не ожидается
     */
    @Test
    void recognizesHelp() throws UsageException {
        assertTrue(parser.parse(new String[]{"--help"}).isHelpRequested());
    }
}
