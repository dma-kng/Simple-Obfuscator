package ru.sut.obfuscator.naming;

import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

/**
 * Генерирует новые имена из трудно различимых символов {@code I}, {@code l} и {@code 1},
 * например {@code IlI1l1}. Имена уникальны (в том числе без учёта регистра, что важно для
 * имён файлов в Windows) и не совпадают с идентификаторами исходного кода.
 */
public class NameGenerator {

    private static final char[] FIRST_SYMBOLS = {'I', 'l'};
    private static final char[] OTHER_SYMBOLS = {'I', 'l', '1'};
    private static final int MIN_TAIL_LENGTH = 5;

    private final Set<String> takenLowerCase = new HashSet<>();
    private long counter;

    /**
     * Создаёт генератор.
     *
     * @param forbidden идентификаторы, с которыми новые имена не должны совпадать
     */
    public NameGenerator(Set<String> forbidden) {
        forbidden.forEach(name -> takenLowerCase.add(toKey(name)));
    }

    /**
     * Возвращает следующее свободное имя.
     *
     * @return новое уникальное имя
     */
    public String next() {
        String candidate;
        do {
            candidate = encode(counter++);
        } while (!takenLowerCase.add(toKey(candidate)));
        return candidate;
    }

    /**
     * Кодирует номер в имя: первая буква — двоичная цифра, остальные — троичные.
     * Разные номера всегда дают разные строки.
     *
     * @param number порядковый номер
     * @return закодированное имя
     */
    static String encode(long number) {
        StringBuilder tail = new StringBuilder();
        long rest = number / FIRST_SYMBOLS.length;
        while (rest > 0 || tail.length() < MIN_TAIL_LENGTH) {
            tail.append(OTHER_SYMBOLS[(int) (rest % OTHER_SYMBOLS.length)]);
            rest /= OTHER_SYMBOLS.length;
        }
        return FIRST_SYMBOLS[(int) (number % FIRST_SYMBOLS.length)] + tail.reverse().toString();
    }

    /**
     * Приводит имя к ключу сравнения без учёта регистра.
     *
     * @param name имя
     * @return ключ
     */
    private static String toKey(String name) {
        return name.toLowerCase(Locale.ROOT);
    }
}
