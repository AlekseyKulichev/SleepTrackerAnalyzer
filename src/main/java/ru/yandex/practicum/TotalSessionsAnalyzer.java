package ru.yandex.practicum;

import java.util.List;

public final class TotalSessionsAnalyzer implements SleepAnalyzer {

    @Override
    public SleepAnalysisResult<Long> apply(List<SleepingSession> sessions) {
        return new SleepAnalysisResult<>("Всего сессий сна", (long) sessions.size());
    }
}
