package ru.sut.obfuscator.parsing;

import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.TypeDeclaration;
import com.github.javaparser.resolution.TypeSolver;
import com.github.javaparser.resolution.declarations.ResolvedReferenceTypeDeclaration;
import com.github.javaparser.resolution.model.SymbolReference;
import com.github.javaparser.symbolsolver.javaparsermodel.JavaParserFacade;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

/**
 * Решатель типов, который находит классы среди переданных пользователем файлов.
 * В отличие от стандартного решателя не требует, чтобы файлы лежали в каталогах по пакетам.
 */
public class SourceTypeSolver implements TypeSolver {

    private final Map<String, TypeDeclaration<?>> typesByQualifiedName = new HashMap<>();
    private TypeSolver parent;

    /**
     * Индексирует все типы из переданных деревьев по полному имени.
     *
     * @param units разобранные файлы
     */
    public SourceTypeSolver(Collection<CompilationUnit> units) {
        units.forEach(this::index);
    }

    /**
     * Добавляет в индекс все именованные типы одного файла.
     *
     * @param unit дерево файла
     */
    private void index(CompilationUnit unit) {
        unit.findAll(TypeDeclaration.class).forEach(type ->
                type.getFullyQualifiedName().ifPresent(name -> typesByQualifiedName.put((String) name, type)));
    }

    /** {@inheritDoc} */
    @Override
    public TypeSolver getParent() {
        return parent;
    }

    /** {@inheritDoc} */
    @Override
    public void setParent(TypeSolver parent) {
        this.parent = parent;
    }

    /** {@inheritDoc} */
    @Override
    public SymbolReference<ResolvedReferenceTypeDeclaration> tryToSolveType(String name) {
        TypeDeclaration<?> type = typesByQualifiedName.get(name);
        if (type == null) {
            return SymbolReference.unsolved();
        }
        return SymbolReference.solved(JavaParserFacade.get(getRoot()).getTypeDeclaration(type));
    }

    /**
     * Модули Java во входных файлах не поддерживаются, поэтому поиск ведётся без учёта модуля.
     *
     * @param name       полное имя типа
     * @param moduleName имя модуля (не используется)
     * @return найденный тип или неразрешённая ссылка
     */
    @Override
    public SymbolReference<ResolvedReferenceTypeDeclaration> tryToSolveTypeInModule(String name, String moduleName) {
        return tryToSolveType(name);
    }
}
