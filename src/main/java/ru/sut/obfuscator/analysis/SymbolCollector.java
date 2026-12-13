package ru.sut.obfuscator.analysis;

import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.Node;
import com.github.javaparser.ast.body.AnnotationDeclaration;
import com.github.javaparser.ast.body.EnumConstantDeclaration;
import com.github.javaparser.ast.body.MethodDeclaration;
import com.github.javaparser.ast.body.Parameter;
import com.github.javaparser.ast.body.RecordDeclaration;
import com.github.javaparser.ast.body.TypeDeclaration;
import com.github.javaparser.ast.body.VariableDeclarator;
import com.github.javaparser.ast.expr.Name;
import com.github.javaparser.ast.expr.SimpleName;
import com.github.javaparser.ast.expr.TypePatternExpr;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ru.sut.obfuscator.parsing.SourceUnit;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Собирает объявленные во входных файлах имена типов, методов и переменных
 * и исключает те, которые переименовывать небезопасно.
 */
public class SymbolCollector {

    private static final Logger LOG = LogManager.getLogger(SymbolCollector.class);

    /** Методы класса Object и методы сериализации: вызываются средой, имена сохраняются. */
    private static final Set<String> RESERVED_METHODS = Set.of(
            "main", "toString", "equals", "hashCode", "clone", "finalize", "getClass",
            "notify", "notifyAll", "wait", "readObject", "writeObject", "readResolve",
            "writeReplace", "readObjectNoData", "values", "valueOf", "ordinal", "name");

    /** Поля, имена которых использует механизм сериализации. */
    private static final Set<String> RESERVED_VARIABLES = Set.of("serialVersionUID", "serialPersistentFields");

    private final OverrideDetector overrideDetector = new OverrideDetector();
    private final Set<String> reservedMethods = new HashSet<>(RESERVED_METHODS);
    private final Set<String> reservedVariables = new HashSet<>(RESERVED_VARIABLES);
    private final Set<String> reservedTypes = new HashSet<>();

    /**
     * Анализирует файлы и возвращает имена, подлежащие переименованию.
     *
     * @param units разобранные файлы
     * @return собранные имена
     */
    public ProjectSymbols collect(List<SourceUnit> units) {
        ProjectSymbols symbols = new ProjectSymbols();
        units.stream().map(SourceUnit::getCompilationUnit).forEach(unit -> collectUnit(unit, symbols));
        symbols.getTypeNames().removeAll(reservedTypes);
        symbols.getMethodNames().removeAll(reservedMethods);
        symbols.getVariableNames().removeAll(reservedVariables);
        logSummary(symbols);
        return symbols;
    }

    /**
     * Собирает имена из одного файла.
     *
     * @param unit    дерево файла
     * @param symbols накопитель имён
     */
    private void collectUnit(CompilationUnit unit, ProjectSymbols symbols) {
        unit.getPackageDeclaration().ifPresent(p -> symbols.getPackageNames().add(p.getNameAsString()));
        unit.findAll(TypeDeclaration.class).forEach(type -> collectType(type, symbols));
        unit.findAll(MethodDeclaration.class).forEach(method -> collectMethod(method, symbols));
        unit.findAll(VariableDeclarator.class).forEach(v -> symbols.getVariableNames().add(v.getNameAsString()));
        unit.findAll(Parameter.class).forEach(p -> symbols.getVariableNames().add(p.getNameAsString()));
        unit.findAll(TypePatternExpr.class).forEach(p -> symbols.getVariableNames().add(p.getNameAsString()));
        unit.findAll(EnumConstantDeclaration.class).forEach(c -> reserveVariable(c.getNameAsString()));
        unit.findAll(RecordDeclaration.class).forEach(this::reserveRecordComponents);
        collectIdentifiers(unit, symbols);
    }

    /**
     * Регистрирует пользовательский тип. Аннотации не переименовываются.
     *
     * @param type    объявление типа
     * @param symbols накопитель имён
     */
    private void collectType(TypeDeclaration<?> type, ProjectSymbols symbols) {
        String name = type.getNameAsString();
        if (type instanceof AnnotationDeclaration) {
            reservedTypes.add(name);
            return;
        }
        symbols.getTypeNames().add(name);
        type.getFullyQualifiedName().ifPresent(symbols.getQualifiedTypeNames()::add);
    }

    /**
     * Регистрирует метод; методы, переопределяющие библиотечные, резервируются.
     *
     * @param method  объявление метода
     * @param symbols накопитель имён
     */
    private void collectMethod(MethodDeclaration method, ProjectSymbols symbols) {
        String name = method.getNameAsString();
        symbols.getMethodNames().add(name);
        if (!reservedMethods.contains(name) && overrideDetector.overridesExternal(method)) {
            LOG.debug("Метод {} переопределяет библиотечный метод, имя сохранено", name);
            reservedMethods.add(name);
        }
    }

    /**
     * Резервирует компоненты record: их имена совпадают с именами методов доступа.
     *
     * @param record объявление record
     */
    private void reserveRecordComponents(RecordDeclaration record) {
        record.getParameters().forEach(parameter -> {
            reserveVariable(parameter.getNameAsString());
            reservedMethods.add(parameter.getNameAsString());
        });
    }

    /**
     * Резервирует имя переменной (не будет переименовано нигде).
     *
     * @param name имя
     */
    private void reserveVariable(String name) {
        reservedVariables.add(name);
    }

    /**
     * Запоминает все идентификаторы файла, чтобы новые имена с ними не совпали.
     *
     * @param unit    дерево файла
     * @param symbols накопитель имён
     */
    private void collectIdentifiers(Node unit, ProjectSymbols symbols) {
        unit.findAll(SimpleName.class).forEach(n -> symbols.getUsedIdentifiers().add(n.getIdentifier()));
        unit.findAll(Name.class).forEach(n -> symbols.getUsedIdentifiers().add(n.getIdentifier()));
    }

    /**
     * Пишет в журнал итоги анализа.
     *
     * @param symbols собранные имена
     */
    private void logSummary(ProjectSymbols symbols) {
        LOG.info("К переименованию: типов {}, методов {}, переменных {}",
                symbols.getTypeNames().size(), symbols.getMethodNames().size(),
                symbols.getVariableNames().size());
        LOG.debug("Сохранены имена методов: {}", reservedMethods);
        LOG.debug("Сохранены имена переменных: {}", reservedVariables);
    }
}
