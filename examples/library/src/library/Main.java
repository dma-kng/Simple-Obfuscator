package library;

import java.util.List;

public class Main {

    private static final int CURRENT_YEAR = 2026;

    public static void main(String[] args) {
        Library library = new Library("Городская библиотека");
        library.add(
                new Book("Война и мир", "Толстой", 1869, Genre.NOVEL),
                new Book("Евгений Онегин", "Пушкин", 1833, Genre.POETRY),
                new EBook("Краткая история времени", "Хокинг", 1988, 4.5),
                new Book("Мастер и Маргарита", "Булгаков", 1967, Genre.NOVEL));

        System.out.println(library.getName() + ": книг " + library.size());
        System.out.println("Создано объектов книг: " + Book.getCreatedCount());

        printTitles(library.sortedTitles());

        BookFilter novels = book -> book.getGenre() == Genre.NOVEL;
        BookFilter old = book -> book.isOlderThan(100, CURRENT_YEAR);
        for (Book book : library.filter(novels.and(old))) {
            System.out.println("Старый роман: " + book.describe());
        }

        for (Book book : library.sortedByYear()) {
            System.out.println(book);
        }

        issueSafely(library, "Война и мир");
        issueSafely(library, "Война и мир");
        issueSafely(library, "Идиот");
        System.out.println("Выдано 'Война и мир': " + library.issuedCount("Война и мир"));

        Library.Statistics statistics = library.statistics();
        for (Genre genre : Genre.values()) {
            System.out.println(genre.getRussianName() + " - " + statistics.count(genre));
        }
        System.out.println("Всего: " + statistics.getTotal());

        int[] years = {1869, 1833, 1988};
        int sum = 0;
        for (int index = 0; index < years.length; index++) {
            sum += years[index];
        }
        System.out.println("Средний год: " + sum / years.length);
        System.out.println(describeGenre(Genre.POETRY));
    }

    private static void printTitles(List<String> titles) {
        int number = 1;
        for (String title : titles) {
            System.out.println(number++ + ". " + title);
        }
    }

    private static void issueSafely(Library library, String title) {
        try {
            library.issue(title);
            System.out.println("Выдана: " + title);
        } catch (LibraryException e) {
            System.out.println("Ошибка: " + e.getMessage() + " - " + e.getBookTitle());
        }
    }

    private static String describeGenre(Genre genre) {
        switch (genre) {
            case NOVEL:
                return "проза";
            case POETRY:
                return "стихи";
            default:
                return "другое";
        }
    }
}
