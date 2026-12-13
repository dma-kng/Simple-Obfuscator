package ru.sut.obfuscator.analysis;

import java.util.Collections;
import java.util.Set;
import java.util.TreeSet;

/**
 * Имена, объявленные во входных файлах и подлежащие переименованию,
 * а также сведения, нужные для проверки ссылок.
 */
public final class ProjectSymbols {

    private final Set<String> typeNames = new TreeSet<>();
    private final Set<String> qualifiedTypeNames = new TreeSet<>();
    private final Set<String> methodNames = new TreeSet<>();
    private final Set<String> variableNames = new TreeSet<>();
    private final Set<String> packageNames = new TreeSet<>();
    private final Set<String> usedIdentifiers = new TreeSet<>();

    /**
     * Возвращает простые имена пользовательских типов, которые будут переименованы.
     *
     * @return изменяемое множество имён типов
     */
    public Set<String> getTypeNames() {
        return typeNames;
    }

    /**
     * Возвращает полные имена пользовательских типов (с пакетом).
     *
     * @return изменяемое множество полных имён
     */
    public Set<String> getQualifiedTypeNames() {
        return qualifiedTypeNames;
    }

    /**
     * Возвращает имена методов, которые будут переименованы.
     *
     * @return изменяемое множество имён методов
     */
    public Set<String> getMethodNames() {
        return methodNames;
    }

    /**
     * Возвращает имена переменных (полей, параметров, локальных), которые будут переименованы.
     *
     * @return изменяемое множество имён переменных
     */
    public Set<String> getVariableNames() {
        return variableNames;
    }

    /**
     * Возвращает имена пакетов входных файлов.
     *
     * @return изменяемое множество имён пакетов
     */
    public Set<String> getPackageNames() {
        return packageNames;
    }

    /**
     * Возвращает все идентификаторы, встречающиеся в исходниках; новые имена не должны с ними совпадать.
     *
     * @return изменяемое множество идентификаторов
     */
    public Set<String> getUsedIdentifiers() {
        return usedIdentifiers;
    }

    /**
     * Проверяет, является ли полное имя типом из входных файлов.
     *
     * @param qualifiedName полное имя типа
     * @return {@code true}, если тип объявлен пользователем
     */
    public boolean isUserType(String qualifiedName) {
        return qualifiedTypeNames.contains(qualifiedName);
    }

    /**
     * Проверяет, является ли имя пакетом из входных файлов.
     *
     * @param name имя пакета
     * @return {@code true}, если это пользовательский пакет
     */
    public boolean isUserPackage(String name) {
        return packageNames.contains(name);
    }

    /**
     * Возвращает неизменяемое представление множества для вывода в журнал.
     *
     * @param names множество имён
     * @return неизменяемое множество
     */
    public static Set<String> view(Set<String> names) {
        return Collections.unmodifiableSet(names);
    }
}
