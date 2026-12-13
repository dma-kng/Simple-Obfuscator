package ru.sut.obfuscator.naming;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Тесты генератора имён.
 */
class NameGeneratorTest {

    /**
     * Имена уникальны без учёта регистра и являются допустимыми идентификаторами Java.
     */
    @Test
    void generatesUniqueValidNames() {
        NameGenerator generator = new NameGenerator(Set.of());
        Set<String> seen = new HashSet<>();
        for (int i = 0; i < 5000; i++) {
            String name = generator.next();
            assertTrue(seen.add(name.toLowerCase(Locale.ROOT)), "повтор: " + name);
            assertTrue(Character.isJavaIdentifierStart(name.charAt(0)));
            assertTrue(name.chars().allMatch(c -> c == 'I' || c == 'l' || c == '1'));
        }
    }

    /**
     * Запрещённые идентификаторы не выдаются.
     */
    @Test
    void skipsForbiddenNames() {
        String first = NameGenerator.encode(0);
        NameGenerator generator = new NameGenerator(Set.of(first));
        assertFalse(generator.next().equals(first));
    }
}
