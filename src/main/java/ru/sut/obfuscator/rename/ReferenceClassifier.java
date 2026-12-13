package ru.sut.obfuscator.rename;

import com.github.javaparser.ast.expr.Expression;
import com.github.javaparser.ast.expr.FieldAccessExpr;
import com.github.javaparser.ast.expr.MethodCallExpr;
import com.github.javaparser.ast.expr.MethodReferenceExpr;
import com.github.javaparser.ast.expr.NameExpr;
import com.github.javaparser.ast.expr.TypeExpr;
import com.github.javaparser.ast.type.ClassOrInterfaceType;
import com.github.javaparser.resolution.types.ResolvedType;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ru.sut.obfuscator.analysis.ProjectSymbols;

/**
 * Определяет, ссылается ли имя в коде на объявление из входных файлов
 * (тогда его нужно переименовать) или на библиотечное (тогда имя сохраняется).
 * Сначала используется решатель символов, при неудаче — эвристика по контексту.
 */
public class ReferenceClassifier {

    private static final Logger LOG = LogManager.getLogger(ReferenceClassifier.class);

    private final ProjectSymbols symbols;

    /**
     * Создаёт классификатор.
     *
     * @param symbols имена из входных файлов
     */
    public ReferenceClassifier(ProjectSymbols symbols) {
        this.symbols = symbols;
    }

    /**
     * Проверяет простое имя переменной. Если разрешить не удалось, считается локальной
     * переменной пользователя.
     *
     * @param expression обращение по простому имени
     * @return {@code true}, если имя нужно переименовать
     */
    public boolean isUserVariable(NameExpr expression) {
        return Resolution.tryResolve(expression::resolve)
                .map(Resolution::isUserDeclaration)
                .orElse(true);
    }

    /**
     * Проверяет обращение к полю через точку ({@code obj.field}).
     *
     * @param access обращение к полю
     * @return {@code true}, если поле пользовательское
     */
    public boolean isUserField(FieldAccessExpr access) {
        return Resolution.tryResolve(access::resolve)
                .map(Resolution::isUserDeclaration)
                .orElseGet(() -> isUserScope(access.getScope(), access));
    }

    /**
     * Проверяет вызов метода.
     *
     * @param call вызов метода
     * @return {@code true}, если вызывается пользовательский метод
     */
    public boolean isUserMethod(MethodCallExpr call) {
        return Resolution.tryResolve(call::resolve)
                .map(Resolution::isUserDeclaration)
                .orElseGet(() -> call.getScope().map(scope -> isUserScope(scope, call)).orElse(true));
    }

    /**
     * Проверяет ссылку на метод ({@code Type::method}).
     *
     * @param reference ссылка на метод
     * @return {@code true}, если метод пользовательский
     */
    public boolean isUserMethod(MethodReferenceExpr reference) {
        return Resolution.tryResolve(reference::resolve)
                .map(Resolution::isUserDeclaration)
                .orElseGet(() -> isUserScope(reference.getScope(), reference));
    }

    /**
     * Проверяет использование типа (объявление переменной, {@code new}, {@code extends} и т.д.).
     * Параметры обобщений ({@code T}) не считаются пользовательскими типами.
     *
     * @param type использование типа
     * @return {@code true}, если это пользовательский тип
     */
    public boolean isUserType(ClassOrInterfaceType type) {
        return Resolution.tryResolve(type::resolve)
                .map(this::isUserResolvedType)
                .orElseGet(() -> type.getScope().map(scope -> isTypeQualifier(scope.asString())).orElse(true));
    }

    /**
     * Проверяет, является ли выражение-квалификатор пакетом или типом пользователя
     * (например, {@code Outer} в {@code Outer.Inner}).
     *
     * @param qualifier квалификатор в виде строки
     * @return {@code true}, если квалификатор пользовательский
     */
    public boolean isTypeQualifier(String qualifier) {
        String lastPart = qualifier.substring(qualifier.lastIndexOf('.') + 1);
        return symbols.isUserPackage(qualifier) || symbols.getTypeNames().contains(lastPart);
    }

    /**
     * Эвристика для случая, когда символ разрешить не удалось: смотрим на выражение слева от точки.
     *
     * @param scope   выражение слева от точки
     * @param context всё выражение (для журнала)
     * @return {@code true}, если слева пользовательский объект или тип
     */
    private boolean isUserScope(Expression scope, Expression context) {
        if (scope.isThisExpr() || scope.isSuperExpr()) {
            return true;
        }
        if (scope instanceof NameExpr name && symbols.getTypeNames().contains(name.getNameAsString())) {
            return true;
        }
        if (scope instanceof TypeExpr typeExpr) {
            return isTypeQualifier(typeExpr.getType().asString());
        }
        boolean user = Resolution.tryResolve(scope::calculateResolvedType)
                .map(this::isUserResolvedType)
                .orElse(false);
        if (!user) {
            LOG.debug("Имя в выражении «{}» считается библиотечным", context);
        }
        return user;
    }

    /**
     * Проверяет, что разрешённый тип — пользовательский класс.
     *
     * @param type разрешённый тип
     * @return {@code true}, если тип объявлен во входных файлах
     */
    private boolean isUserResolvedType(ResolvedType type) {
        return type.isReferenceType() && type.asReferenceType().getTypeDeclaration()
                .map(Resolution::isUserDeclaration)
                .orElse(false);
    }
}
