package ru.sut.obfuscator.cli;

import java.nio.file.Path;
import java.util.List;

/**
 * Параметры запуска обфускатора, полученные из командной строки.
 */
public final class CommandLineOptions {

    private final List<Path> inputs;
    private final Path outputDirectory;
    private final boolean keepComments;
    private final boolean helpRequested;

    /**
     * Создаёт набор параметров.
     *
     * @param inputs          пути к входным .java файлам или каталогам
     * @param outputDirectory каталог для результата
     * @param keepComments    сохранять ли комментарии в результате
     * @param helpRequested   запрошена ли справка
     */
    public CommandLineOptions(List<Path> inputs, Path outputDirectory,
                              boolean keepComments, boolean helpRequested) {
        this.inputs = List.copyOf(inputs);
        this.outputDirectory = outputDirectory;
        this.keepComments = keepComments;
        this.helpRequested = helpRequested;
    }

    /**
     * Возвращает входные пути.
     *
     * @return неизменяемый список путей к файлам или каталогам
     */
    public List<Path> getInputs() {
        return inputs;
    }

    /**
     * Возвращает каталог для результата.
     *
     * @return путь к выходному каталогу
     */
    public Path getOutputDirectory() {
        return outputDirectory;
    }

    /**
     * Сообщает, нужно ли сохранять комментарии.
     *
     * @return {@code true}, если комментарии сохраняются
     */
    public boolean isKeepComments() {
        return keepComments;
    }

    /**
     * Сообщает, запрошена ли справка.
     *
     * @return {@code true}, если нужно только показать справку
     */
    public boolean isHelpRequested() {
        return helpRequested;
    }
}
