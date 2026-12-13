package shapes;

import shapes.util.Geometry;
import shapes.util.Geometry.Pair;

import java.util.ArrayList;
import java.util.List;

import static shapes.util.Geometry.format;
import static shapes.util.Geometry.UNITS;

public class App {

    private int width = 7;

    public static void main(String[] args) throws InterruptedException {
        List<AbstractShape> shapes = new ArrayList<>();
        shapes.add(new Circle("c1", 1.5));
        shapes.add(new Rect("r1", 2, 3));
        shapes.add(new Rect("sq", 4));
        for (AbstractShape shape : shapes) {
            Thread thread = new Thread(shape);
            thread.start();
            thread.join();
        }
        System.out.println("total: " + format(Geometry.total(shapes)));
        Shape largest = Geometry.largest(shapes);
        System.out.println("largest: " + largest.label());
        if (largest instanceof Rect rect) {
            Rect.Corner corner = rect.corner();
            System.out.println(corner.describe());
        }
        var pair = new Pair("pi", Math.PI);
        System.out.println(pair.show() + " " + pair.key() + " " + UNITS);
        System.out.println(Geometry.format(2.0, v -> "[" + v + "]"));
        System.out.println("created: " + AbstractShape.counter() + " eps " + Shape.PRECISION);
        new App().shadow(3);
        String text = String.valueOf(args.length);
        System.out.println(text.length());
    }

    private void shadow(int width) {
        System.out.println(width + " " + this.width);
        int[] data = new int[width];
        System.out.println(data.length);
    }
}
