package ru.sut.obfuscator.io;

import com.github.javaparser.ast.body.TypeDeclaration;
import com.github.javaparser.printer.DefaultPrettyPrinter;
import com.github.javaparser.printer.configuration.DefaultConfigurationOption;
import com.github.javaparser.printer.configuration.DefaultPrinterConfiguration;
import com.github.javaparser.printer.configuration.DefaultPrinterConfiguration.ConfigOption;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ru.sut.obfuscator.ObfuscationException;
import ru.sut.obfuscator.parsing.SourceUnit;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Записывает обфусцированные файлы. Файл называется по новому имени главного класса
 * и кладётся в подкаталог, соответствующий пакету.
 */
public class ObfuscatedFileWriter {

    private static final Logger LOG = LogManager.getLogger(ObfuscatedFileWriter.class);

    private final DefaultPrettyPrinter printer;

    /**
     * Создаёт объект записи.
     *
     * @param keepComments сохранять ли комментарии
     */
    public ObfuscatedFileWriter(boolean keepComments) {
        DefaultPrinterConfiguration configuration = new DefaultPrinterConfiguration();
        if (!keepComments) {
            configuration.removeOption(new DefaultConfigurationOption(ConfigOption.PRINT_COMMENTS));
            configuration.removeOption(new DefaultConfigurationOption(ConfigOption.PRINT_JAVADOC));
        }
        this.printer = new DefaultPrettyPrinter(configuration);
    }

    /**
     * Записывает все файлы в каталог.
     *
     * @param units           обфусцированные файлы
     * @param outputDirectory выходной каталог
     * @return пути к записанным файлам
     * @throws ObfuscationException при ошибке записи или совпадении путей выходных файлов
     */
    public List<Path> write(List<SourceUnit> units, Path outputDirectory) throws ObfuscationException {
        List<Path> written = new ArrayList<>();
        Set<Path> targets = new HashSet<>();
        for (SourceUnit unit : units) {
            Path target = targetPath(unit, outputDirectory);
            if (!targets.add(target)) {
                throw new ObfuscationException("Два входных файла дают один выходной: " + target);
            }
            writeFile(target, printer.print(unit.getCompilationUnit()));
            LOG.info("{} -> {}", unit.getSourcePath().getFileName(), outputDirectory.relativize(target));
            written.add(target);
        }
        return written;
    }

    /**
     * Вычисляет путь выходного файла.
     *
     * @param unit            файл
     * @param outputDirectory выходной каталог
     * @return путь выходного файла
     */
    private Path targetPath(SourceUnit unit, Path outputDirectory) {
        String fileName = unit.getPrimaryType()
                .map(TypeDeclaration::getNameAsString)
                .map(name -> name + ".java")
                .orElse(unit.getSourcePath().getFileName().toString());
        Path directory = outputDirectory;
        for (String part : unit.getPackageName().split("\\.")) {
            directory = part.isEmpty() ? directory : directory.resolve(part);
        }
        return directory.resolve(fileName);
    }

    /**
     * Записывает текст в файл, создавая каталоги.
     *
     * @param target  путь файла
     * @param content содержимое
     * @throws ObfuscationException при ошибке ввода-вывода
     */
    private void writeFile(Path target, String content) throws ObfuscationException {
        try {
            Files.createDirectories(target.getParent());
            Files.writeString(target, content, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new ObfuscationException("Не удалось записать файл: " + target, e);
        }
    }
}
