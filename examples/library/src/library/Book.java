package library;

import java.util.Objects;

/**
 * Книга в библиотеке.
 */
public class Book implements Comparable<Book> {

    private static int createdCount = 0;

    private final String title;
    private final String author;
    private final int year;
    protected Genre genre;

    public Book(String title, String author, int year, Genre genre) {
        this.title = title;
        this.author = author;
        this.year = year;
        this.genre = genre;
        createdCount++;
    }

    public String getTitle() {
        return title;
    }

    public String getAuthor() {
        return author;
    }

    public int getYear() {
        return year;
    }

    public Genre getGenre() {
        return genre;
    }

    public static int getCreatedCount() {
        return createdCount;
    }

    // переопределяется в EBook
    public String describe() {
        return title + " (" + author + ", " + year + ")";
    }

    public boolean isOlderThan(int age, int currentYear) {
        int bookAge = currentYear - year;
        return bookAge > age;
    }

    @Override
    public int compareTo(Book other) {
        return Integer.compare(year, other.year);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Book book)) {
            return false;
        }
        return year == book.year && title.equals(book.title);
    }

    @Override
    public int hashCode() {
        return Objects.hash(title, year);
    }

    @Override
    public String toString() {
        return "Book{" + describe() + "}";
    }
}
