package ru.yandex.practicum;

public record SleepAnalysisResult<T>(String description, T value) {

    public SleepAnalysisResult {
        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException("Описание результата не должно быть пустым.");
        }

        if (value == null) {
            throw new IllegalArgumentException("Значение результата не должно быть пустым.");
        }
    }
}
