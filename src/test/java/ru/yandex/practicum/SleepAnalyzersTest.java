package ru.yandex.practicum;

import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

final class SleepAnalyzersTest {

    private static SleepingSession session(String start, String end, SleepQuality quality) {
        return new SleepingSession(
                LocalDateTime.parse(start),
                LocalDateTime.parse(end),
                quality
        );
    }

    @Test
    void countsAllSessions() {
        List<SleepingSession> sessions = List.of(
                session("2025-10-01T22:15", "2025-10-02T08:00", SleepQuality.GOOD),
                session("2025-10-02T23:00", "2025-10-03T08:00", SleepQuality.NORMAL)
        );

        assertEquals(2L, new TotalSessionsAnalyzer().apply(sessions).value());
    }

    @Test
    void countsNoSessions() {
        assertEquals(0L, new TotalSessionsAnalyzer().apply(List.of()).value());
    }

    @Test
    void findsMinimumDuration() {
        List<SleepingSession> sessions = List.of(
                session("2025-10-01T22:00", "2025-10-02T06:00", SleepQuality.GOOD),
                session("2025-10-02T14:30", "2025-10-02T15:20", SleepQuality.NORMAL)
        );

        assertEquals(50L, new MinimumDurationAnalyzer().apply(sessions).value());
    }

    @Test
    void minimumDurationForEmptyInputIsZero() {
        assertEquals(0L, new MinimumDurationAnalyzer().apply(List.of()).value());
    }

    @Test
    void findsMaximumDuration() {
        List<SleepingSession> sessions = List.of(
                session("2025-10-01T22:00", "2025-10-02T06:00", SleepQuality.GOOD),
                session("2025-10-02T14:30", "2025-10-02T15:20", SleepQuality.NORMAL)
        );

        assertEquals(480L, new MaximumDurationAnalyzer().apply(sessions).value());
    }

    @Test
    void maximumDurationForEmptyInputIsZero() {
        assertEquals(0L, new MaximumDurationAnalyzer().apply(List.of()).value());
    }

    @Test
    void findsAverageDuration() {
        List<SleepingSession> sessions = List.of(
                session("2025-10-01T22:00", "2025-10-02T06:00", SleepQuality.GOOD),
                session("2025-10-02T14:30", "2025-10-02T15:20", SleepQuality.NORMAL)
        );

        assertEquals(265.0, new AverageDurationAnalyzer().apply(sessions).value());
    }

    @Test
    void averageDurationForEmptyInputIsZero() {
        assertEquals(0.0, new AverageDurationAnalyzer().apply(List.of()).value());
    }

    @Test
    void countsBadQualitySessions() {
        List<SleepingSession> sessions = List.of(
                session("2025-10-01T22:00", "2025-10-02T06:00", SleepQuality.BAD),
                session("2025-10-02T14:30", "2025-10-02T15:20", SleepQuality.NORMAL)
        );

        assertEquals(1L, new BadQualityAnalyzer().apply(sessions).value());
    }

    @Test
    void badQualityCountForEmptyInputIsZero() {
        assertEquals(0L, new BadQualityAnalyzer().apply(List.of()).value());
    }

    @Test
    void countsNightWithoutSleepBetweenTwoLoggedNights() {
        List<SleepingSession> sessions = List.of(
                session("2025-10-01T22:00", "2025-10-02T06:00", SleepQuality.GOOD),
                session("2025-10-03T22:00", "2025-10-04T06:00", SleepQuality.GOOD)
        );

        assertEquals(1L, new SleeplessNightsAnalyzer().apply(sessions).value());
    }

    @Test
    void countsSleeplessNightsRegardlessOfSessionOrder() {
        List<SleepingSession> sessions = List.of(
                session("2025-10-03T22:00", "2025-10-04T06:00", SleepQuality.GOOD),
                session("2025-10-01T22:00", "2025-10-02T06:00", SleepQuality.GOOD)
        );

        assertEquals(1L, new SleeplessNightsAnalyzer().apply(sessions).value());
    }

    @Test
    void treatsSleepFromTwoUntilSevenAsNightSleep() {
        List<SleepingSession> sessions = List.of(
                session("2025-10-01T14:00", "2025-10-01T15:00", SleepQuality.NORMAL),
                session("2025-10-02T02:00", "2025-10-02T07:00", SleepQuality.GOOD),
                session("2025-10-03T14:00", "2025-10-03T15:00", SleepQuality.NORMAL)
        );

        assertEquals(1L, new SleeplessNightsAnalyzer().apply(sessions).value());
    }

    @Test
    void treatsSleepFromElevenUntilThreeAsNightSleep() {
        List<SleepingSession> sessions = List.of(
                session("2025-10-01T23:00", "2025-10-02T03:00", SleepQuality.GOOD)
        );

        assertEquals(0L, new SleeplessNightsAnalyzer().apply(sessions).value());
    }

    @Test
    void returnsZeroSleeplessNightsForEmptyLog() {
        assertEquals(0L, new SleeplessNightsAnalyzer().apply(List.of()).value());
    }

    @Test
    void countsNightAfterNoonStartAsNextPotentialNight() {
        List<SleepingSession> sessions = List.of(
                session("2025-10-01T14:00", "2025-10-01T15:00", SleepQuality.NORMAL),
                session("2025-10-02T14:00", "2025-10-02T15:00", SleepQuality.NORMAL)
        );

        assertEquals(1L, new SleeplessNightsAnalyzer().apply(sessions).value());
    }

    @Test
    void classifiesOwlFromLateBedtimeAndWakeup() {
        List<SleepingSession> sessions = List.of(
                session("2025-10-01T23:30", "2025-10-02T09:30", SleepQuality.GOOD)
        );

        assertEquals(Chronotype.OWL, new ChronotypeAnalyzer().apply(sessions).value());
    }

    @Test
    void classifiesLarkFromEarlyBedtimeAndWakeup() {
        List<SleepingSession> sessions = List.of(
                session("2025-10-01T21:30", "2025-10-02T06:30", SleepQuality.GOOD)
        );

        assertEquals(Chronotype.LARK, new ChronotypeAnalyzer().apply(sessions).value());
    }

    @Test
    void tiesAndDaytimeSessionsResolveToPigeon() {
        List<SleepingSession> sessions = List.of(
                session("2025-10-01T23:30", "2025-10-02T09:30", SleepQuality.GOOD),
                session("2025-10-02T21:30", "2025-10-03T06:30", SleepQuality.GOOD),
                session("2025-10-03T14:00", "2025-10-03T15:00", SleepQuality.GOOD)
        );

        assertEquals(Chronotype.PIGEON, new ChronotypeAnalyzer().apply(sessions).value());
    }

    @Test
    void ignoresMultipleDaytimeSessionsWhenClassifyingChronotype() {
        List<SleepingSession> sessions = List.of(
                session("2025-10-01T23:30", "2025-10-02T09:30", SleepQuality.GOOD),
                session("2025-10-02T07:00", "2025-10-02T11:00", SleepQuality.NORMAL),
                session("2025-10-02T14:00", "2025-10-02T15:00", SleepQuality.NORMAL),
                session("2025-10-03T07:00", "2025-10-03T11:00", SleepQuality.NORMAL)
        );

        assertEquals(Chronotype.OWL, new ChronotypeAnalyzer().apply(sessions).value());
    }

    @Test
    void returnsPigeonWhenThereAreNoNightSessions() {
        List<SleepingSession> sessions = List.of(
                session("2025-10-01T07:00", "2025-10-01T11:00", SleepQuality.NORMAL),
                session("2025-10-01T14:00", "2025-10-01T15:00", SleepQuality.NORMAL)
        );

        assertEquals(Chronotype.PIGEON, new ChronotypeAnalyzer().apply(sessions).value());
    }

    @Test
    void rejectsSessionWithEndBeforeStart() {
        assertThrows(
                IllegalArgumentException.class,
                () -> session("2025-10-02T08:00", "2025-10-01T22:00", SleepQuality.GOOD)
        );
    }
}
