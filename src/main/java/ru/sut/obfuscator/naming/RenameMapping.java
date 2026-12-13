package ru.sut.obfuscator.naming;

import ru.sut.obfuscator.analysis.ProjectSymbols;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Таблицы соответствия «старое имя → новое имя» для типов, методов и переменных.
 * Одно и то же старое имя всегда получает одно и то же новое имя, поэтому
 * перегрузка, переопределение и области видимости сохраняются.
 */
public final class RenameMapping {

    private final Map<String, String> types;
    private final Map<String, String> methods;
    private final Map<String, String> variables;

    /**
     * Создаёт таблицы.
     *
     * @param types     соответствие для типов
     * @param methods   соответствие для методов
     * @param variables соответствие для переменных
     */
    private RenameMapping(Map<String, String> types, Map<String, String> methods,
                          Map<String, String> variables) {
        this.types = Collections.unmodifiableMap(types);
        this.methods = Collections.unmodifiableMap(methods);
        this.variables = Collections.unmodifiableMap(variables);
    }

    /**
     * Строит таблицы для собранных имён.
     *
     * @param symbols   имена, подлежащие переименованию
     * @param generator генератор новых имён
     * @return таблицы соответствия
     */
    public static RenameMapping build(ProjectSymbols symbols, NameGenerator generator) {
        return new RenameMapping(
                assign(symbols.getTypeNames(), generator),
                assign(symbols.getMethodNames(), generator),
                assign(symbols.getVariableNames(), generator));
    }

    /**
     * Назначает новые имена в порядке исходных.
     *
     * @param names     исходные имена
     * @param generator генератор
     * @return упорядоченное соответствие
     */
    private static Map<String, String> assign(Collection<String> names, NameGenerator generator) {
        Map<String, String> result = new LinkedHashMap<>();
        names.forEach(name -> result.put(name, generator.next()));
        return result;
    }

    /**
     * Возвращает новое имя типа.
     *
     * @param name старое имя
     * @return новое имя, если тип переименовывается
     */
    public Optional<String> type(String name) {
        return Optional.ofNullable(types.get(name));
    }

    /**
     * Возвращает новое имя метода.
     *
     * @param name старое имя
     * @return новое имя, если метод переименовывается
     */
    public Optional<String> method(String name) {
        return Optional.ofNullable(methods.get(name));
    }

    /**
     * Возвращает новое имя переменной.
     *
     * @param name старое имя
     * @return новое имя, если переменная переименовывается
     */
    public Optional<String> variable(String name) {
        return Optional.ofNullable(variables.get(name));
    }

    /**
     * Возвращает таблицу типов.
     *
     * @return неизменяемая таблица
     */
    public Map<String, String> getTypes() {
        return types;
    }

    /**
     * Возвращает таблицу методов.
     *
     * @return неизменяемая таблица
     */
    public Map<String, String> getMethods() {
        return methods;
    }

    /**
     * Возвращает таблицу переменных.
     *
     * @return неизменяемая таблица
     */
    public Map<String, String> getVariables() {
        return variables;
    }
}
