package ru.sut.obfuscator;

/**
 * Исключение, сигнализирующее об ошибке в процессе обфускации
 * (ошибка чтения, синтаксическая ошибка во входном файле, конфликт имён выходных файлов и т.п.).
 */
public class ObfuscationException extends Exception {

    /**
     * Создаёт исключение с сообщением.
     *
     * @param message описание ошибки
     */
    public ObfuscationException(String message) {
        super(message);
    }

    /**
     * Создаёт исключение с сообщением и причиной.
     *
     * @param message описание ошибки
     * @param cause   исходное исключение
     */
    public ObfuscationException(String message, Throwable cause) {
        super(message, cause);
    }
}
