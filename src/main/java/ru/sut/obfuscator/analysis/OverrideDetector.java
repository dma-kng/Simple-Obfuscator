package ru.sut.obfuscator.analysis;

import com.github.javaparser.ast.Node;
import com.github.javaparser.ast.body.EnumConstantDeclaration;
import com.github.javaparser.ast.body.MethodDeclaration;
import com.github.javaparser.ast.body.TypeDeclaration;
import com.github.javaparser.ast.expr.ObjectCreationExpr;
import com.github.javaparser.resolution.declarations.ResolvedReferenceTypeDeclaration;
import com.github.javaparser.resolution.types.ResolvedReferenceType;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ru.sut.obfuscator.rename.Resolution;

import java.util.Optional;
import java.util.stream.Stream;

/**
 * Определяет, переопределяет ли метод метод внешнего (библиотечного) типа.
 * Такие методы ({@code toString}, {@code run}, {@code compareTo} и т.д.) переименовывать нельзя,
 * иначе изменится поведение программы.
 */
public class OverrideDetector {

    private static final Logger LOG = LogManager.getLogger(OverrideDetector.class);

    /**
     * Проверяет метод. Если иерархию типов определить не удалось, метод считается
     * переопределяющим (безопасный вариант — имя сохраняется).
     *
     * @param method объявление метода
     * @return {@code true}, если имя метода нужно сохранить
     */
    public boolean overridesExternal(MethodDeclaration method) {
        if (method.isStatic() || method.isPrivate()) {
            return false;
        }
        try {
            return hasExternalMethod(resolveOwner(method), method);
        } catch (RuntimeException e) {
            LOG.warn("Не удалось определить иерархию для метода {}: имя сохранено ({})",
                    method.getNameAsString(), e.getMessage());
            return true;
        }
    }

    /**
     * Находит тип, которому принадлежит метод (в том числе анонимный класс или константу enum).
     *
     * @param method объявление метода
     * @return объявление типа-владельца
     */
    private ResolvedReferenceTypeDeclaration resolveOwner(MethodDeclaration method) {
        Node parent = method.getParentNode().orElseThrow();
        if (parent instanceof ObjectCreationExpr creation) {
            return creation.getType().resolve().asReferenceType().getTypeDeclaration().orElseThrow();
        }
        if (parent instanceof EnumConstantDeclaration constant) {
            return constant.findAncestor(TypeDeclaration.class).orElseThrow().resolve();
        }
        return method.findAncestor(TypeDeclaration.class).orElseThrow().resolve();
    }

    /**
     * Ищет среди типа и его предков внешний тип с методом того же имени и числа параметров.
     *
     * @param owner  тип-владелец
     * @param method проверяемый метод
     * @return {@code true}, если такой метод найден
     */
    private boolean hasExternalMethod(ResolvedReferenceTypeDeclaration owner, MethodDeclaration method) {
        String name = method.getNameAsString();
        int arity = method.getParameters().size();
        return Stream.concat(Stream.of(owner), ancestorsOf(owner))
                .filter(type -> !Resolution.isUserDeclaration(type))
                .flatMap(type -> type.getDeclaredMethods().stream())
                .anyMatch(candidate -> candidate.getName().equals(name)
                        && candidate.getNumberOfParams() == arity);
    }

    /**
     * Возвращает всех предков типа.
     *
     * @param type объявление типа
     * @return поток объявлений предков
     */
    private Stream<ResolvedReferenceTypeDeclaration> ancestorsOf(ResolvedReferenceTypeDeclaration type) {
        return type.getAllAncestors().stream()
                .map(ResolvedReferenceType::getTypeDeclaration)
                .flatMap(Optional::stream);
    }
}
