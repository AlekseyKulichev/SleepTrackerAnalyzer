package ru.yandex.practicum;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

public final class SleepTrackerApp {

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd.MM.yy HH:mm");

    private static final List<SleepAnalyzer> ANALYZERS = List.of(
            new TotalSessionsAnalyzer(),
            new MinimumDurationAnalyzer(),
            new MaximumDurationAnalyzer(),
            new AverageDurationAnalyzer(),
            new BadQualityAnalyzer(),
            new SleeplessNightsAnalyzer(),
            new ChronotypeAnalyzer()
    );

    private SleepTrackerApp() {
    }

    public static void main(String[] args) throws IOException {
        if (args.length != 1) {
            System.err.println(
                    "Использование: java ru.yandex.practicum.SleepTrackerApp <путь-к-файлу>"
            );
            return;
        }

        List<SleepingSession> sessions = loadSessions(Path.of(args[0]));

        ANALYZERS.stream()
                .map(analyzer -> analyzer.apply(sessions))
                .forEach(result -> System.out.println(
                        result.description() + ": " + displayValue(result.value())
                ));
    }

    static List<SleepingSession> loadSessions(Path file) throws IOException {
        return Files.readAllLines(file)
                .stream()
                .filter(line -> !line.isBlank())
                .map(SleepTrackerApp::parseSession)
                .collect(Collectors.toList());
    }

    private static SleepingSession parseSession(String line) {
        String[] parts = line.split(";", -1);

        if (parts.length != 3) {
            throw new IllegalArgumentException("Некорректная запись сна: " + line);
        }

        try {
            LocalDateTime start = LocalDateTime.parse(parts[0].trim(), DATE_FORMAT);
            LocalDateTime end = LocalDateTime.parse(parts[1].trim(), DATE_FORMAT);
            SleepQuality quality = SleepQuality.valueOf(
                    parts[2].trim().toUpperCase(Locale.ROOT)
            );

            return new SleepingSession(start, end, quality);
        } catch (RuntimeException exception) {
            throw new IllegalArgumentException(
                    "Не удалось разобрать запись сна: " + line,
                    exception
            );
        }
    }

    private static String displayValue(Object value) {
        if (value instanceof Chronotype chronotype) {
            return chronotype.russianName();
        }

        return String.valueOf(value);
    }
}
