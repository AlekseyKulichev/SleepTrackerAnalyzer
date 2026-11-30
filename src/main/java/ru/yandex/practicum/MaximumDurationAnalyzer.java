package ru.yandex.practicum;

import java.util.List;

public final class MaximumDurationAnalyzer implements SleepAnalyzer {

    @Override
    public SleepAnalysisResult<Long> apply(List<SleepingSession> sessions) {
        long maximum = sessions.stream()
                .mapToLong(SleepingSession::durationMinutes)
                .max()
                .orElse(0);

        return new SleepAnalysisResult<>("Максимальная продолжительность сессии (мин)", maximum);
    }
}
