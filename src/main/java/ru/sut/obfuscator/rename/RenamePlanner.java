package ru.sut.obfuscator.rename;

import com.github.javaparser.ast.ImportDeclaration;
import com.github.javaparser.ast.Node;
import com.github.javaparser.ast.body.CompactConstructorDeclaration;
import com.github.javaparser.ast.body.ConstructorDeclaration;
import com.github.javaparser.ast.body.MethodDeclaration;
import com.github.javaparser.ast.body.Parameter;
import com.github.javaparser.ast.body.TypeDeclaration;
import com.github.javaparser.ast.body.VariableDeclarator;
import com.github.javaparser.ast.expr.FieldAccessExpr;
import com.github.javaparser.ast.expr.MethodCallExpr;
import com.github.javaparser.ast.expr.MethodReferenceExpr;
import com.github.javaparser.ast.expr.Name;
import com.github.javaparser.ast.expr.NameExpr;
import com.github.javaparser.ast.expr.SimpleName;
import com.github.javaparser.ast.expr.SuperExpr;
import com.github.javaparser.ast.expr.ThisExpr;
import com.github.javaparser.ast.expr.TypePatternExpr;
import com.github.javaparser.ast.type.ClassOrInterfaceType;
import ru.sut.obfuscator.analysis.ProjectSymbols;
import ru.sut.obfuscator.naming.RenameMapping;
import ru.sut.obfuscator.parsing.SourceUnit;

import java.util.List;
import java.util.Optional;

/**
 * Обходит синтаксические деревья и составляет план переименования:
 * объявления переименовываются всегда, а использования — только если
 * они ссылаются на объявления из входных файлов.
 */
public class RenamePlanner {

    private final ProjectSymbols symbols;
    private final RenameMapping mapping;
    private final ReferenceClassifier classifier;

    /**
     * Создаёт планировщик.
     *
     * @param symbols имена из входных файлов
     * @param mapping таблицы новых имён
     */
    public RenamePlanner(ProjectSymbols symbols, RenameMapping mapping) {
        this.symbols = symbols;
        this.mapping = mapping;
        this.classifier = new ReferenceClassifier(symbols);
    }

    /**
     * Составляет план для всех файлов.
     *
     * @param units разобранные файлы
     * @return план переименования
     */
    public RenamePlan plan(List<SourceUnit> units) {
        RenamePlan plan = new RenamePlan();
        units.forEach(unit -> unit.getCompilationUnit().walk(node -> planDeclaration(node, plan)));
        units.forEach(unit -> unit.getCompilationUnit().walk(node -> planReference(node, plan)));
        return plan;
    }

    /**
     * Планирует переименование объявлений.
     *
     * @param node узел дерева
     * @param plan план
     */
    private void planDeclaration(Node node, RenamePlan plan) {
        if (node instanceof TypeDeclaration<?> type) {
            renameWith(type.getName(), mapping.type(type.getNameAsString()), plan);
        } else if (node instanceof ConstructorDeclaration constructor) {
            renameWith(constructor.getName(), mapping.type(constructor.getNameAsString()), plan);
        } else if (node instanceof CompactConstructorDeclaration constructor) {
            renameWith(constructor.getName(), mapping.type(constructor.getNameAsString()), plan);
        } else if (node instanceof MethodDeclaration method) {
            renameWith(method.getName(), mapping.method(method.getNameAsString()), plan);
        } else if (node instanceof VariableDeclarator variable) {
            renameWith(variable.getName(), mapping.variable(variable.getNameAsString()), plan);
        } else if (node instanceof Parameter parameter) {
            renameWith(parameter.getName(), mapping.variable(parameter.getNameAsString()), plan);
        } else if (node instanceof TypePatternExpr pattern) {
            renameWith(pattern.getName(), mapping.variable(pattern.getNameAsString()), plan);
        }
    }

    /**
     * Планирует переименование использований имён.
     *
     * @param node узел дерева
     * @param plan план
     */
    private void planReference(Node node, RenamePlan plan) {
        if (node instanceof ClassOrInterfaceType type) {
            planTypeReference(type, plan);
        } else if (node instanceof NameExpr name) {
            planNameExpr(name, plan);
        } else if (node instanceof FieldAccessExpr access) {
            planFieldAccess(access, plan);
        } else if (node instanceof MethodCallExpr call) {
            planMethodCall(call, plan);
        } else if (node instanceof MethodReferenceExpr reference) {
            planMethodReference(reference, plan);
        } else if (node instanceof ImportDeclaration declaration) {
            planImport(declaration, plan);
        } else if (node instanceof ThisExpr thisExpr) {
            thisExpr.getTypeName().ifPresent(name -> planQualifierName(name, plan));
        } else if (node instanceof SuperExpr superExpr) {
            superExpr.getTypeName().ifPresent(name -> planQualifierName(name, plan));
        }
    }

    /**
     * Планирует переименование использования типа.
     *
     * @param type использование типа
     * @param plan план
     */
    private void planTypeReference(ClassOrInterfaceType type, RenamePlan plan) {
        Optional<String> newName = mapping.type(type.getNameAsString());
        if (newName.isPresent() && classifier.isUserType(type)) {
            plan.rename(type.getName(), newName.get());
        }
    }

    /**
     * Планирует переименование простого имени: переменной или типа (например, {@code Util.run()}).
     *
     * @param expression простое имя
     * @param plan       план
     */
    private void planNameExpr(NameExpr expression, RenamePlan plan) {
        String name = expression.getNameAsString();
        Optional<String> newVariable = mapping.variable(name);
        if (newVariable.isPresent()) {
            if (classifier.isUserVariable(expression)) {
                plan.rename(expression.getName(), newVariable.get());
            }
            return;
        }
        mapping.type(name).ifPresent(newName -> plan.rename(expression.getName(), newName));
    }

    /**
     * Планирует переименование обращения через точку: к полю или к вложенному типу.
     *
     * @param access обращение
     * @param plan   план
     */
    private void planFieldAccess(FieldAccessExpr access, RenamePlan plan) {
        String name = access.getNameAsString();
        Optional<String> newVariable = mapping.variable(name);
        if (newVariable.isPresent()) {
            if (classifier.isUserField(access)) {
                plan.rename(access.getName(), newVariable.get());
            }
            return;
        }
        mapping.type(name)
                .filter(newName -> classifier.isTypeQualifier(access.getScope().toString()))
                .ifPresent(newName -> plan.rename(access.getName(), newName));
    }

    /**
     * Планирует переименование вызова метода.
     *
     * @param call вызов
     * @param plan план
     */
    private void planMethodCall(MethodCallExpr call, RenamePlan plan) {
        Optional<String> newName = mapping.method(call.getNameAsString());
        if (newName.isPresent() && classifier.isUserMethod(call)) {
            plan.rename(call.getName(), newName.get());
        }
    }

    /**
     * Планирует переименование ссылки на метод.
     *
     * @param reference ссылка на метод
     * @param plan      план
     */
    private void planMethodReference(MethodReferenceExpr reference, RenamePlan plan) {
        Optional<String> newName = mapping.method(reference.getIdentifier());
        if (newName.isPresent() && classifier.isUserMethod(reference)) {
            String value = newName.get();
            plan.add(() -> reference.setIdentifier(value));
        }
    }

    /**
     * Планирует переименование в import: пользовательские типы и статически импортируемые члены.
     *
     * @param declaration объявление import
     * @param plan        план
     */
    private void planImport(ImportDeclaration declaration, RenamePlan plan) {
        Name name = declaration.getName();
        if (declaration.isStatic() && !declaration.isAsterisk()) {
            planStaticMember(name, plan);
            name.getQualifier().ifPresent(qualifier -> planQualifiedTypes(qualifier, plan));
            return;
        }
        planQualifiedTypes(name, plan);
    }

    /**
     * Переименовывает статически импортированный метод или поле пользовательского типа.
     *
     * @param name полное имя члена класса
     * @param plan план
     */
    private void planStaticMember(Name name, RenamePlan plan) {
        boolean userOwner = name.getQualifier().map(q -> symbols.isUserType(q.asString())).orElse(false);
        if (userOwner) {
            mapping.method(name.getIdentifier())
                    .or(() -> mapping.variable(name.getIdentifier()))
                    .ifPresent(newName -> plan.rename(name, newName));
        }
    }

    /**
     * Переименовывает все части полного имени, которые являются пользовательскими типами.
     *
     * @param name полное имя (например, {@code pkg.Outer.Inner})
     * @param plan план
     */
    private void planQualifiedTypes(Name name, RenamePlan plan) {
        Optional<Name> current = Optional.of(name);
        while (current.isPresent()) {
            Name part = current.get();
            if (symbols.isUserType(part.asString())) {
                mapping.type(part.getIdentifier()).ifPresent(newName -> plan.rename(part, newName));
            }
            current = part.getQualifier();
        }
    }

    /**
     * Переименовывает имя типа в конструкциях {@code Outer.this} и {@code Outer.super}.
     *
     * @param name имя типа
     * @param plan план
     */
    private void planQualifierName(Name name, RenamePlan plan) {
        mapping.type(name.getIdentifier()).ifPresent(newName -> plan.rename(name, newName));
    }

    /**
     * Добавляет переименование, если для имени есть новое значение.
     *
     * @param name    узел имени
     * @param newName новое имя (может отсутствовать)
     * @param plan    план
     */
    private void renameWith(SimpleName name, Optional<String> newName, RenamePlan plan) {
        newName.ifPresent(value -> plan.rename(name, value));
    }
}
