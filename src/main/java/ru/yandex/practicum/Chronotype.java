package ru.yandex.practicum;

public enum Chronotype {
    OWL("сова"),
    LARK("жаворонок"),
    PIGEON("голубь");

    private final String russianName;

    Chronotype(String russianName) {
        this.russianName = russianName;
    }

    public String russianName() {
        return russianName;
    }
}
