package ru.sut.obfuscator.io;

import ru.sut.obfuscator.ObfuscationException;
import ru.sut.obfuscator.naming.RenameMapping;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Сохраняет таблицу соответствия старых и новых имён в текстовый файл mapping.txt.
 * Файл нужен для отладки и не должен передаваться вместе с обфусцированным кодом.
 */
public class MappingWriter {

    /** Имя файла с таблицей соответствия. */
    public static final String FILE_NAME = "mapping.txt";

    /**
     * Записывает таблицу в выходной каталог.
     *
     * @param mapping         таблицы новых имён
     * @param outputDirectory выходной каталог
     * @return путь к записанному файлу
     * @throws ObfuscationException при ошибке записи
     */
    public Path write(RenameMapping mapping, Path outputDirectory) throws ObfuscationException {
        List<String> lines = new ArrayList<>();
        appendSection(lines, "Классы", mapping.getTypes());
        appendSection(lines, "Методы", mapping.getMethods());
        appendSection(lines, "Переменные", mapping.getVariables());
        Path target = outputDirectory.resolve(FILE_NAME);
        try {
            Files.createDirectories(outputDirectory);
            Files.write(target, lines, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new ObfuscationException("Не удалось записать " + target, e);
        }
        return target;
    }

    /**
     * Добавляет раздел таблицы.
     *
     * @param lines  накопитель строк
     * @param title  заголовок раздела
     * @param values соответствие имён
     */
    private void appendSection(List<String> lines, String title, Map<String, String> values) {
        lines.add("# " + title);
        lines.addAll(values.entrySet().stream()
                .map(entry -> entry.getKey() + " -> " + entry.getValue())
                .collect(Collectors.toList()));
        lines.add("");
    }
}
