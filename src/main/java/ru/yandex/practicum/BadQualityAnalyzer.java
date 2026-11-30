package ru.yandex.practicum;

import java.util.List;

public final class BadQualityAnalyzer implements SleepAnalyzer {

    @Override
    public SleepAnalysisResult<Long> apply(List<SleepingSession> sessions) {
        long count = sessions.stream()
                .filter(session -> session.quality() == SleepQuality.BAD)
                .count();

        return new SleepAnalysisResult<>("Сессий с плохим качеством сна", count);
    }
}
