package shapes;

public interface Shape {

    double PRECISION = 0.001;

    double area();

    default double perimeterHint() {
        return Math.sqrt(area()) * 4;
    }

    default String label() {
        return "S" + Math.round(area()) + "/" + Math.round(perimeterHint());
    }
}
