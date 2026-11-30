package ru.yandex.practicum;

import java.time.LocalTime;
import java.util.List;

public final class ChronotypeAnalyzer implements SleepAnalyzer {

    private static final LocalTime OWL_BEDTIME = LocalTime.of(23, 0);
    private static final LocalTime OWL_WAKE_UP = LocalTime.of(9, 0);
    private static final LocalTime LARK_BEDTIME = LocalTime.of(22, 0);
    private static final LocalTime LARK_WAKE_UP = LocalTime.of(7, 0);

    @Override
    public SleepAnalysisResult<Chronotype> apply(List<SleepingSession> sessions) {
        List<SleepingSession> nightSessions = sessions.stream()
                .filter(SleepingSession::isNightSession)
                .toList();

        long owls = nightSessions.stream()
                .filter(this::isOwl)
                .count();
        long larks = nightSessions.stream()
                .filter(this::isLark)
                .count();
        long pigeons = nightSessions.size() - owls - larks;

        Chronotype mostFrequent = Chronotype.PIGEON;

        if (owls > larks && owls > pigeons) {
            mostFrequent = Chronotype.OWL;
        } else if (larks > owls && larks > pigeons) {
            mostFrequent = Chronotype.LARK;
        }

        return new SleepAnalysisResult<>("Ваш хронотип", mostFrequent);
    }

    private boolean isOwl(SleepingSession session) {
        return session.start().toLocalTime().isAfter(OWL_BEDTIME)
                && session.end().toLocalTime().isAfter(OWL_WAKE_UP);
    }

    private boolean isLark(SleepingSession session) {
        return session.start().toLocalTime().isBefore(LARK_BEDTIME)
                && session.end().toLocalTime().isBefore(LARK_WAKE_UP);
    }
}
