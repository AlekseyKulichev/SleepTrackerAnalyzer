package ru.yandex.practicum;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.stream.LongStream;

public record SleepingSession(LocalDateTime start, LocalDateTime end, SleepQuality quality) {

    public SleepingSession {
        if (start == null || end == null || quality == null) {
            throw new IllegalArgumentException("Поля сессии сна не должны быть пустыми.");
        }

        if (end.isBefore(start)) {
            throw new IllegalArgumentException(
                    "Время пробуждения не может быть раньше засыпания."
            );
        }
    }

    public long durationMinutes() {
        return ChronoUnit.MINUTES.between(start, end);
    }

    public boolean overlapsNightWindow() {
        LocalDate firstDate = start.toLocalDate();
        long daysBetween = ChronoUnit.DAYS.between(firstDate, end.toLocalDate());

        return LongStream.rangeClosed(0, daysBetween)
                .mapToObj(firstDate::plusDays)
                .anyMatch(this::overlapsNightWindowOn);
    }

    public boolean isNightSession() {
        return overlapsNightWindow();
    }

    private boolean overlapsNightWindowOn(LocalDate date) {
        LocalDateTime midnight = date.atStartOfDay();
        LocalDateTime sixAm = midnight.plusHours(6);

        return start.isBefore(sixAm) && end.isAfter(midnight);
    }
}
