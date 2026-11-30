package ru.yandex.practicum;

import java.util.List;

public final class MinimumDurationAnalyzer implements SleepAnalyzer {

    @Override
    public SleepAnalysisResult<Long> apply(List<SleepingSession> sessions) {
        long minimum = sessions.stream()
                .mapToLong(SleepingSession::durationMinutes)
                .min()
                .orElse(0);

        return new SleepAnalysisResult<>("Минимальная продолжительность сессии (мин)", minimum);
    }
}
