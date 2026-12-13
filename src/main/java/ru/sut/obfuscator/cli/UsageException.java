package ru.sut.obfuscator.cli;

/**
 * Исключение, выбрасываемое при неверных аргументах командной строки.
 */
public class UsageException extends Exception {

    /**
     * Создаёт исключение с сообщением для пользователя.
     *
     * @param message описание ошибки в аргументах
     */
    public UsageException(String message) {
        super(message);
    }
}
