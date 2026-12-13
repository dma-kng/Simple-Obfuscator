package shapes;

public class Rect extends AbstractShape {

    private final double width;
    private final double height;

    public Rect(String id, double width, double height) {
        super(id);
        this.width = width;
        this.height = height;
    }

    public Rect(String id, double side) {
        this(id, side, side);
    }

    @Override
    public double area() {
        return width * height;
    }

    @Override
    public double perimeter() {
        return 2 * (width + height);
    }

    public Corner corner() {
        return new Corner(width, height);
    }

    public class Corner {
        private final double x;
        private final double y;

        Corner(double x, double y) {
            this.x = x;
            this.y = y;
        }

        public String describe() {
            return Rect.this.id + " corner (" + x + ", " + y + ")";
        }
    }
}
