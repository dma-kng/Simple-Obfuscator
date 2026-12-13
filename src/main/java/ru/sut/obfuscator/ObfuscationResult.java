package ru.sut.obfuscator;

import ru.sut.obfuscator.naming.RenameMapping;

import java.nio.file.Path;
import java.util.List;

/**
 * Итог работы обфускатора.
 */
public final class ObfuscationResult {

    private final List<Path> outputFiles;
    private final RenameMapping mapping;
    private final int renamedOccurrences;

    /**
     * Создаёт итог.
     *
     * @param outputFiles        записанные файлы
     * @param mapping            таблицы новых имён
     * @param renamedOccurrences число переименованных вхождений
     */
    public ObfuscationResult(List<Path> outputFiles, RenameMapping mapping, int renamedOccurrences) {
        this.outputFiles = List.copyOf(outputFiles);
        this.mapping = mapping;
        this.renamedOccurrences = renamedOccurrences;
    }

    /**
     * Возвращает записанные файлы.
     *
     * @return пути выходных файлов
     */
    public List<Path> getOutputFiles() {
        return outputFiles;
    }

    /**
     * Возвращает таблицы новых имён.
     *
     * @return соответствие имён
     */
    public RenameMapping getMapping() {
        return mapping;
    }

    /**
     * Возвращает число переименованных вхождений имён.
     *
     * @return количество
     */
    public int getRenamedOccurrences() {
        return renamedOccurrences;
    }
}
