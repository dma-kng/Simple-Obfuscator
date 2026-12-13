package ru.sut.obfuscator.cli;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Разбирает аргументы командной строки в {@link CommandLineOptions}.
 */
public class ArgumentParser {

    /** Каталог результата по умолчанию. */
    public static final Path DEFAULT_OUTPUT = Path.of("obfuscated");

    /** Текст справки по использованию программы. */
    public static final String USAGE = String.join(System.lineSeparator(),
            "Использование: java -jar java-obfuscator.jar [параметры] <файл.java|каталог>...",
            "",
            "Параметры:",
            "  -o, --output <каталог>  каталог для обфусцированных файлов (по умолчанию: obfuscated)",
            "  -k, --keep-comments     не удалять комментарии",
            "  -h, --help              показать эту справку",
            "",
            "Пример: java -jar java-obfuscator.jar -o out src/Main.java src/Util.java");

    /**
     * Разбирает аргументы.
     *
     * @param args аргументы командной строки
     * @return разобранные параметры
     * @throws UsageException если аргументы заданы неверно
     */
    public CommandLineOptions parse(String[] args) throws UsageException {
        List<Path> inputs = new ArrayList<>();
        Path output = DEFAULT_OUTPUT;
        boolean keepComments = false;
        for (int i = 0; i < args.length; i++) {
            String arg = args[i];
            switch (arg) {
                case "-h", "--help" -> {
                    return new CommandLineOptions(List.of(), output, false, true);
                }
                case "-k", "--keep-comments" -> keepComments = true;
                case "-o", "--output" -> output = toPath(requireValue(args, ++i, arg));
                default -> inputs.add(toInputPath(arg));
            }
        }
        if (inputs.isEmpty()) {
            throw new UsageException("Не указан ни один входной файл.");
        }
        return new CommandLineOptions(inputs, output, keepComments, false);
    }

    /**
     * Возвращает значение параметра, следующее за ключом.
     *
     * @param args  все аргументы
     * @param index индекс ожидаемого значения
     * @param key   имя ключа (для сообщения об ошибке)
     * @return значение параметра
     * @throws UsageException если значение отсутствует
     */
    private String requireValue(String[] args, int index, String key) throws UsageException {
        if (index >= args.length || args[index].startsWith("-")) {
            throw new UsageException("После " + key + " нужно указать каталог.");
        }
        return args[index];
    }

    /**
     * Проверяет, что аргумент похож на входной путь, а не на неизвестный ключ.
     *
     * @param arg аргумент командной строки
     * @return путь
     * @throws UsageException если передан неизвестный ключ
     */
    private Path toInputPath(String arg) throws UsageException {
        if (arg.startsWith("-")) {
            throw new UsageException("Неизвестный параметр: " + arg);
        }
        return toPath(arg);
    }

    /**
     * Преобразует строку в путь.
     *
     * @param value строковое представление пути
     * @return путь
     * @throws UsageException если строка не является допустимым путём
     */
    private Path toPath(String value) throws UsageException {
        try {
            return Path.of(value);
        } catch (java.nio.file.InvalidPathException e) {
            throw new UsageException("Недопустимый путь: " + value);
        }
    }
}
