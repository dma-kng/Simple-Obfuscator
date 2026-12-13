import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Простой калькулятор выражений в обратной польской записи.
 */
public class Calculator {

    private final Deque<Double> stack = new ArrayDeque<>();
    private int operations;

    public double evaluate(String expression) {
        stack.clear();
        for (String token : expression.trim().split("\\s+")) {
            processToken(token);
        }
        return stack.pop();
    }

    private void processToken(String token) {
        if (isOperator(token)) {
            double right = stack.pop();
            double left = stack.pop();
            stack.push(apply(token.charAt(0), left, right));
            operations++;
        } else {
            stack.push(Double.parseDouble(token));
        }
    }

    private boolean isOperator(String token) {
        return token.length() == 1 && "+-*/".indexOf(token.charAt(0)) >= 0;
    }

    private double apply(char operator, double left, double right) {
        return switch (operator) {
            case '+' -> left + right;
            case '-' -> left - right;
            case '*' -> left * right;
            default -> left / right;
        };
    }

    public int getOperations() {
        return operations;
    }

    public static void main(String[] args) {
        Calculator calculator = new Calculator();
        String[] expressions = {"3 4 +", "5 1 2 + 4 * + 3 -", "2 3 4 * +", "10 4 /"};
        for (String expression : expressions) {
            System.out.println(expression + " = " + calculator.evaluate(expression));
        }
        System.out.println("Операций: " + calculator.getOperations());
        Runnable task = new Runnable() {
            @Override
            public void run() {
                System.out.println("Готово");
            }
        };
        task.run();
    }
}
