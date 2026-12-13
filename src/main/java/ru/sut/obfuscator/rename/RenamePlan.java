package ru.sut.obfuscator.rename;

import com.github.javaparser.ast.expr.Name;
import com.github.javaparser.ast.expr.SimpleName;

import java.util.ArrayList;
import java.util.List;

/**
 * План переименования: список отложенных изменений синтаксического дерева.
 * Изменения применяются только после анализа всех файлов, чтобы решатель символов
 * во время анализа видел исходные имена.
 */
public class RenamePlan {

    private final List<Runnable> actions = new ArrayList<>();

    /**
     * Добавляет переименование простого имени.
     *
     * @param name    узел имени
     * @param newName новое имя
     */
    public void rename(SimpleName name, String newName) {
        actions.add(() -> name.setIdentifier(newName));
    }

    /**
     * Добавляет переименование последней части составного имени (например, в import).
     *
     * @param name    узел составного имени
     * @param newName новое имя
     */
    public void rename(Name name, String newName) {
        actions.add(() -> name.setIdentifier(newName));
    }

    /**
     * Добавляет произвольное изменение.
     *
     * @param action изменение дерева
     */
    public void add(Runnable action) {
        actions.add(action);
    }

    /**
     * Применяет все изменения.
     */
    public void apply() {
        actions.forEach(Runnable::run);
    }

    /**
     * Возвращает число запланированных изменений.
     *
     * @return количество изменений
     */
    public int size() {
        return actions.size();
    }
}
