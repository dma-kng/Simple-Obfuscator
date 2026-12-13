package library;

public class LibraryException extends Exception {

    private final String bookTitle;

    public LibraryException(String message, String bookTitle) {
        super(message);
        this.bookTitle = bookTitle;
    }

    public String getBookTitle() {
        return bookTitle;
    }
}
