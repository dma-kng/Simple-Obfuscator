package library;

public enum Genre {
    NOVEL("Роман"),
    SCIENCE("Наука"),
    POETRY("Поэзия");

    private final String russianName;

    Genre(String russianName) {
        this.russianName = russianName;
    }

    public String getRussianName() {
        return russianName;
    }
}
