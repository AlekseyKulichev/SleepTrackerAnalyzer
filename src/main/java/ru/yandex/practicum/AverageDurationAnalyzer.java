package ru.yandex.practicum;

import java.util.List;

public final class AverageDurationAnalyzer implements SleepAnalyzer {

    @Override
    public SleepAnalysisResult<Double> apply(List<SleepingSession> sessions) {
        double average = sessions.stream()
                .mapToLong(SleepingSession::durationMinutes)
                .average()
                .orElse(0.0);

        return new SleepAnalysisResult<>("Средняя продолжительность сессии (мин)", average);
    }
}
