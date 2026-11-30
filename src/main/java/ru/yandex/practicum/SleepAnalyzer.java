package ru.yandex.practicum;

import java.util.List;
import java.util.function.Function;

public interface SleepAnalyzer
        extends Function<List<SleepingSession>, SleepAnalysisResult<?>> {
}
