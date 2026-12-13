package shapes;

public abstract class AbstractShape implements Shape, Runnable {

    protected final String id;
    private static int counter;

    protected AbstractShape(String id) {
        this.id = id;
        counter++;
    }

    public static int counter() {
        return counter;
    }

    public abstract double perimeter();

    @Override
    public void run() {
        System.out.printf("%s area=%.2f perimeter=%.2f%n", id, area(), perimeter());
    }
}
