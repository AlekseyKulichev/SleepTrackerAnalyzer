package ru.yandex.practicum;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;
import java.util.stream.LongStream;

public final class SleeplessNightsAnalyzer implements SleepAnalyzer {

    private static final LocalTime NOON = LocalTime.NOON;

    @Override
    public SleepAnalysisResult<Long> apply(List<SleepingSession> sessions) {
        if (sessions.isEmpty()) {
            return new SleepAnalysisResult<>("Бессонных ночей", 0L);
        }

        List<SleepingSession> orderedSessions = sessions.stream()
                .sorted(Comparator.comparing(SleepingSession::start)
                        .thenComparing(SleepingSession::end))
                .toList();
        SleepingSession firstSession = orderedSessions.get(0);
        SleepingSession lastSession = orderedSessions.stream()
                .max(Comparator.comparing(SleepingSession::end))
                .orElseThrow();

        LocalDate firstNight = firstPotentialNight(firstSession);
        LocalDate lastNight = lastSession.end().toLocalDate();

        long nightCount = ChronoUnit.DAYS.between(firstNight, lastNight) + 1;
        long sleeplessNights = LongStream.range(0, Math.max(0, nightCount))
                .mapToObj(firstNight::plusDays)
                .filter(night -> sessions.stream()
                        .noneMatch(session -> overlapsNight(session, night)))
                .count();

        return new SleepAnalysisResult<>("Бессонных ночей", sleeplessNights);
    }

    private LocalDate firstPotentialNight(SleepingSession firstSession) {
        LocalDate startDate = firstSession.start().toLocalDate();
        LocalTime startTime = firstSession.start().toLocalTime();

        if (startTime.isBefore(NOON)) {
            return startDate;
        }

        return startDate.plusDays(1);
    }

    private boolean overlapsNight(SleepingSession session, LocalDate night) {
        LocalDateTime midnight = night.atStartOfDay();
        LocalDateTime sixAm = midnight.plusHours(6);

        return session.start().isBefore(sixAm)
                && session.end().isAfter(midnight);
    }
}