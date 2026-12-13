package ru.sut.obfuscator.rename;

import com.github.javaparser.resolution.declarations.AssociableToAST;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.Optional;
import java.util.function.Supplier;

/**
 * Вспомогательные методы для работы с решателем символов JavaParser.
 */
public final class Resolution {

    private static final Logger LOG = LogManager.getLogger(Resolution.class);

    /**
     * Закрытый конструктор: класс содержит только статические методы.
     */
    private Resolution() {
    }

    /**
     * Проверяет, объявлен ли символ во входных файлах.
     * Пользовательские объявления связаны с узлом синтаксического дерева, библиотечные — нет.
     *
     * @param declaration объявление, полученное от решателя
     * @return {@code true}, если объявление пользовательское
     */
    public static boolean isUserDeclaration(Object declaration) {
        return declaration instanceof AssociableToAST associable && associable.toAst().isPresent();
    }

    /**
     * Выполняет разрешение символа, не прерывая работу при неудаче.
     *
     * @param resolver действие разрешения
     * @param <T>      тип результата
     * @return результат или пустое значение, если символ разрешить не удалось
     */
    public static <T> Optional<T> tryResolve(Supplier<T> resolver) {
        try {
            return Optional.ofNullable(resolver.get());
        } catch (RuntimeException | StackOverflowError e) {
            LOG.trace("Символ не разрешён: {}", e.getMessage());
            return Optional.empty();
        }
    }
}
