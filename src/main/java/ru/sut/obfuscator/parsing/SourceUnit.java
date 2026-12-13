package ru.sut.obfuscator.parsing;

import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.TypeDeclaration;

import java.nio.file.Path;
import java.util.Optional;

/**
 * Разобранный исходный файл: путь, синтаксическое дерево и главный (одноимённый файлу) тип.
 */
public final class SourceUnit {

    private final Path sourcePath;
    private final CompilationUnit compilationUnit;
    private final TypeDeclaration<?> primaryType;

    /**
     * Создаёт описание исходного файла.
     *
     * @param sourcePath      путь к исходному файлу
     * @param compilationUnit синтаксическое дерево файла
     * @param primaryType     тип, по имени которого назван файл (может быть {@code null})
     */
    public SourceUnit(Path sourcePath, CompilationUnit compilationUnit, TypeDeclaration<?> primaryType) {
        this.sourcePath = sourcePath;
        this.compilationUnit = compilationUnit;
        this.primaryType = primaryType;
    }

    /**
     * Возвращает путь к исходному файлу.
     *
     * @return путь
     */
    public Path getSourcePath() {
        return sourcePath;
    }

    /**
     * Возвращает синтаксическое дерево.
     *
     * @return дерево файла
     */
    public CompilationUnit getCompilationUnit() {
        return compilationUnit;
    }

    /**
     * Возвращает главный тип файла. Узел дерева сохраняется, поэтому после
     * переименования по нему можно узнать новое имя файла.
     *
     * @return главный тип, если он есть
     */
    public Optional<TypeDeclaration<?>> getPrimaryType() {
        return Optional.ofNullable(primaryType);
    }

    /**
     * Возвращает имя пакета файла.
     *
     * @return имя пакета или пустая строка для пакета по умолчанию
     */
    public String getPackageName() {
        return compilationUnit.getPackageDeclaration()
                .map(declaration -> declaration.getNameAsString())
                .orElse("");
    }
}
