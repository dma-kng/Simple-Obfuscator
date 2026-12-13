package ru.sut.obfuscator.parsing;

import com.github.javaparser.JavaParser;
import com.github.javaparser.ParseResult;
import com.github.javaparser.ParserConfiguration;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.TypeDeclaration;
import com.github.javaparser.symbolsolver.JavaSymbolSolver;
import com.github.javaparser.symbolsolver.resolution.typesolvers.CombinedTypeSolver;
import com.github.javaparser.symbolsolver.resolution.typesolvers.ReflectionTypeSolver;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ru.sut.obfuscator.ObfuscationException;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Разбирает исходные файлы в синтаксические деревья и подключает к ним
 * решатель символов, чтобы можно было определить, к какому объявлению относится имя.
 */
public class SourceParser {

    private static final Logger LOG = LogManager.getLogger(SourceParser.class);

    private final JavaParser parser;

    /**
     * Создаёт парсер для Java 17 с кодировкой UTF-8.
     */
    public SourceParser() {
        ParserConfiguration configuration = new ParserConfiguration()
                .setLanguageLevel(ParserConfiguration.LanguageLevel.JAVA_17)
                .setCharacterEncoding(StandardCharsets.UTF_8);
        this.parser = new JavaParser(configuration);
    }

    /**
     * Разбирает все файлы и настраивает разрешение символов.
     *
     * @param files пути к .java файлам
     * @return разобранные файлы
     * @throws ObfuscationException если файл не читается или содержит синтаксические ошибки
     */
    public List<SourceUnit> parse(List<Path> files) throws ObfuscationException {
        List<SourceUnit> units = new ArrayList<>();
        for (Path file : files) {
            units.add(parseFile(file));
        }
        attachSymbolSolver(units);
        return units;
    }

    /**
     * Разбирает один файл.
     *
     * @param file путь к файлу
     * @return разобранный файл
     * @throws ObfuscationException при ошибке чтения или синтаксической ошибке
     */
    private SourceUnit parseFile(Path file) throws ObfuscationException {
        LOG.debug("Разбор файла {}", file);
        ParseResult<CompilationUnit> result;
        try {
            result = parser.parse(file);
        } catch (IOException e) {
            throw new ObfuscationException("Не удалось прочитать файл: " + file, e);
        }
        CompilationUnit unit = result.getResult()
                .filter(cu -> result.isSuccessful())
                .orElseThrow(() -> syntaxError(file, result));
        return new SourceUnit(file, unit, findPrimaryType(unit));
    }

    /**
     * Формирует исключение с описанием синтаксических ошибок.
     *
     * @param file   файл с ошибкой
     * @param result результат разбора
     * @return исключение для выброса
     */
    private ObfuscationException syntaxError(Path file, ParseResult<CompilationUnit> result) {
        String problems = result.getProblems().stream()
                .map(problem -> "  " + problem.getVerboseMessage())
                .collect(Collectors.joining(System.lineSeparator()));
        return new ObfuscationException("Синтаксическая ошибка в файле " + file
                + System.lineSeparator() + problems);
    }

    /**
     * Находит тип, по имени которого назван файл; если такого нет, берёт первый public тип.
     *
     * @param unit дерево файла
     * @return главный тип или {@code null}
     */
    private TypeDeclaration<?> findPrimaryType(CompilationUnit unit) {
        return unit.getPrimaryType()
                .or(() -> unit.getTypes().stream().filter(TypeDeclaration::isPublic).findFirst())
                .orElse(null);
    }

    /**
     * Подключает решатель символов: сначала ищутся типы из входных файлов, затем из JDK.
     *
     * @param units разобранные файлы
     */
    private void attachSymbolSolver(List<SourceUnit> units) {
        List<CompilationUnit> trees = units.stream()
                .map(SourceUnit::getCompilationUnit)
                .collect(Collectors.toList());
        CombinedTypeSolver typeSolver = new CombinedTypeSolver(
                new SourceTypeSolver(trees), new ReflectionTypeSolver());
        JavaSymbolSolver symbolSolver = new JavaSymbolSolver(typeSolver);
        trees.forEach(symbolSolver::inject);
    }
}
