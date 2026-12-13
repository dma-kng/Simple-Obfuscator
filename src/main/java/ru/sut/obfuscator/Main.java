package ru.sut.obfuscator;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ru.sut.obfuscator.cli.ArgumentParser;
import ru.sut.obfuscator.cli.CommandLineOptions;
import ru.sut.obfuscator.cli.UsageException;

/**
 * Точка входа консольного приложения.
 * Коды завершения: 0 — успех, 1 — неверные аргументы, 2 — ошибка обработки, 3 — внутренняя ошибка.
 */
public final class Main {

    /** Код успешного завершения. */
    public static final int EXIT_OK = 0;
    /** Код завершения при неверных аргументах. */
    public static final int EXIT_USAGE = 1;
    /** Код завершения при ошибке обработки файлов. */
    public static final int EXIT_FAILURE = 2;
    /** Код завершения при непредвиденной ошибке. */
    public static final int EXIT_INTERNAL = 3;

    private static final Logger LOG = LogManager.getLogger(Main.class);

    /**
     * Закрытый конструктор: класс не создаётся.
     */
    private Main() {
    }

    /**
     * Запускает обфускатор.
     *
     * @param args аргументы командной строки
     */
    public static void main(String[] args) {
        System.exit(run(args));
    }

    /**
     * Выполняет программу и возвращает код завершения (удобно для тестов).
     *
     * @param args аргументы командной строки
     * @return код завершения
     */
    public static int run(String[] args) {
        try {
            CommandLineOptions options = new ArgumentParser().parse(args);
            if (options.isHelpRequested()) {
                LOG.info(ArgumentParser.USAGE);
                return EXIT_OK;
            }
            return obfuscate(options);
        } catch (UsageException e) {
            LOG.error(e.getMessage());
            LOG.info(ArgumentParser.USAGE);
            return EXIT_USAGE;
        } catch (ObfuscationException e) {
            LOG.error("Ошибка: {}", e.getMessage());
            LOG.debug("Подробности", e);
            return EXIT_FAILURE;
        } catch (RuntimeException e) {
            LOG.fatal("Непредвиденная ошибка", e);
            return EXIT_INTERNAL;
        }
    }

    /**
     * Запускает обфускацию и выводит итог.
     *
     * @param options параметры запуска
     * @return код завершения
     * @throws ObfuscationException при ошибке обработки
     */
    private static int obfuscate(CommandLineOptions options) throws ObfuscationException {
        LOG.info("Запуск обфускации, результат в {}", options.getOutputDirectory().toAbsolutePath());
        ObfuscationResult result = new Obfuscator().run(options);
        LOG.info("Готово: обработано файлов {}", result.getOutputFiles().size());
        return EXIT_OK;
    }
}
