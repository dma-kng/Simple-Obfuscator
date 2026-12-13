package library;

@FunctionalInterface
public interface BookFilter {

    boolean accept(Book book);

    default BookFilter and(BookFilter other) {
        return book -> accept(book) && other.accept(book);
    }
}
