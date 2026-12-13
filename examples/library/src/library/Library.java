package library;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class Library {

    private final String name;
    private final List<Book> books = new ArrayList<>();
    private final Map<String, Integer> issued = new HashMap<>();

    public Library(String name) {
        this.name = name;
    }

    public void add(Book... newBooks) {
        for (Book book : newBooks) {
            books.add(book);
        }
    }

    public void issue(String title) throws LibraryException {
        Book book = find(title);
        if (book == null) {
            throw new LibraryException("Книга не найдена", title);
        }
        issued.merge(title, 1, Integer::sum);
    }

    public int issuedCount(String title) {
        return issued.getOrDefault(title, 0);
    }

    private Book find(String title) {
        for (int i = 0; i < books.size(); i++) {
            if (books.get(i).getTitle().equals(title)) {
                return books.get(i);
            }
        }
        return null;
    }

    public List<Book> filter(BookFilter filter) {
        List<Book> result = new ArrayList<>();
        books.forEach(book -> {
            if (filter.accept(book)) {
                result.add(book);
            }
        });
        return result;
    }

    public List<String> sortedTitles() {
        return books.stream()
                .sorted(Comparator.comparing(Book::getTitle))
                .map(Book::getTitle)
                .collect(Collectors.toList());
    }

    public List<Book> sortedByYear() {
        List<Book> copy = new ArrayList<>(books);
        copy.sort(new Comparator<Book>() {
            @Override
            public int compare(Book first, Book second) {
                return first.compareTo(second);
            }
        });
        return copy;
    }

    public Statistics statistics() {
        Statistics statistics = new Statistics();
        for (Book book : books) {
            statistics.count(book);
        }
        return statistics;
    }

    public String getName() {
        return name;
    }

    public int size() {
        return books.size();
    }

    public static class Statistics {

        private final Map<Genre, Integer> byGenre = new HashMap<>();
        private int total;

        void count(Book book) {
            total++;
            byGenre.merge(book.getGenre(), 1, Integer::sum);
        }

        public int getTotal() {
            return total;
        }

        public int count(Genre genre) {
            return byGenre.getOrDefault(genre, 0);
        }
    }
}
