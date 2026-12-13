package shapes.util;

import shapes.Shape;

import java.util.List;
import java.util.function.Function;

public final class Geometry {

    public static final String UNITS = "cm";

    private Geometry() {
    }

    public static double total(List<? extends Shape> shapes) {
        return shapes.stream().mapToDouble(Shape::area).sum();
    }

    public static <T extends Shape> T largest(List<T> shapes) {
        T best = null;
        for (T shape : shapes) {
            if (best == null || shape.area() > best.area()) {
                best = shape;
            }
        }
        return best;
    }

    public static String format(double value) {
        return String.format("%.2f %s", value, UNITS);
    }

    public static String format(double value, Function<Double, String> formatter) {
        return formatter.apply(value);
    }

    public record Pair(String key, double value) {
        public String show() {
            return key + "=" + format(value);
        }
    }
}
