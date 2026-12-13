package library;

public class EBook extends Book {

    private final double sizeMb;

    public EBook(String title, String author, int year, double sizeMb) {
        super(title, author, year, Genre.SCIENCE);
        this.sizeMb = sizeMb;
    }

    public double getSizeMb() {
        return sizeMb;
    }

    @Override
    public String describe() {
        return super.describe() + " [" + sizeMb + " MB]";
    }
}
