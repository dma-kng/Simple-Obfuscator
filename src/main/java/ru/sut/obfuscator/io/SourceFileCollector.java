package ru.sut.obfuscator.io;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ru.sut.obfuscator.ObfuscationException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Собирает список .java файлов по путям, переданным пользователем.
 * Путь может указывать на файл или на каталог (обходится рекурсивно).
 */
public class SourceFileCollector {

    private static final Logger LOG = LogManager.getLogger(SourceFileCollector.class);
    private static final String JAVA_EXTENSION = ".java";
    private static final Set<String> SKIPPED_FILES = Set.of("package-info.java", "module-info.java");

    /**
     * Возвращает отсортированный список уникальных .java файлов.
     *
     * @param inputs пути к файлам или каталогам
     * @return список абсолютных путей к исходным файлам
     * @throws ObfuscationException если путь не существует, не является .java файлом
     *                              или не найдено ни одного файла
     */
    public List<Path> collect(Collection<Path> inputs) throws ObfuscationException {
        Set<Path> files = new java.util.TreeSet<>();
        for (Path input : inputs) {
            files.addAll(collectOne(input.toAbsolutePath().normalize()));
        }
        if (files.isEmpty()) {
            throw new ObfuscationException("Не найдено ни одного .java файла.");
        }
        LOG.info("Найдено исходных файлов: {}", files.size());
        return List.copyOf(files);
    }

    /**
     * Обрабатывает один входной путь.
     *
     * @param input абсолютный путь
     * @return найденные файлы
     * @throws ObfuscationException если путь некорректен
     */
    private List<Path> collectOne(Path input) throws ObfuscationException {
        if (!Files.exists(input)) {
            throw new ObfuscationException("Файл не найден: " + input);
        }
        if (Files.isDirectory(input)) {
            return walkDirectory(input);
        }
        if (!isJavaFile(input)) {
            throw new ObfuscationException("Ожидался файл с расширением .java: " + input);
        }
        return isSkipped(input) ? List.of() : List.of(input);
    }

    /**
     * Рекурсивно ищет .java файлы в каталоге.
     *
     * @param directory каталог
     * @return найденные файлы
     * @throws ObfuscationException при ошибке чтения каталога
     */
    private List<Path> walkDirectory(Path directory) throws ObfuscationException {
        try (Stream<Path> paths = Files.walk(directory)) {
            return paths.filter(Files::isRegularFile)
                    .filter(this::isJavaFile)
                    .filter(path -> !isSkipped(path))
                    .collect(Collectors.toList());
        } catch (IOException | java.io.UncheckedIOException e) {
            throw new ObfuscationException("Не удалось прочитать каталог: " + directory, e);
        }
    }

    /**
     * Проверяет расширение файла.
     *
     * @param path путь к файлу
     * @return {@code true}, если это .java файл
     */
    private boolean isJavaFile(Path path) {
        return path.getFileName().toString().endsWith(JAVA_EXTENSION);
    }

    /**
     * Проверяет, нужно ли пропустить служебный файл (package-info, module-info).
     *
     * @param path путь к файлу
     * @return {@code true}, если файл пропускается
     */
    private boolean isSkipped(Path path) {
        boolean skipped = SKIPPED_FILES.contains(path.getFileName().toString());
        if (skipped) {
            LOG.warn("Служебный файл пропущен: {}", path);
        }
        return skipped;
    }
}
