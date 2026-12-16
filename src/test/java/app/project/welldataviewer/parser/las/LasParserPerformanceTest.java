package app.project.welldataviewer.parser.las;

import app.project.welldataviewer.parser.ParsedLog;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;
// test only runs with -Dperf=true,  because it can affect normal build speed and other testing
// run with ./mvnw test "-Dtest=LasParserPerformanceTest" "-Dperf=true"
@Tag("performance")
@EnabledIfSystemProperty(named = "perf", matches = "true")
public class LasParserPerformanceTest {

    private final LasParser parser = new LasParser();

    @TempDir
    Path folder;

    @ParameterizedTest(name = "{0} rows x {1} curves")
    @CsvSource({"10000, 20", "100000, 20", "250000, 20"})   // 250k x 20 is about the 50 MB upload limit
    void parsesLargeFile(int rows, int curves) throws Exception {
        Path file = LargeLasFile.write(folder, rows, curves);

        Runtime runtime = Runtime.getRuntime();
        System.gc();
        long memoryBefore = runtime.totalMemory() - runtime.freeMemory();
        long start = System.nanoTime();

        // limit time to catch big changes in performance
        ParsedLog log = assertTimeoutPreemptively(Duration.ofSeconds(60), () -> {
            try (Reader reader = Files.newBufferedReader(file)) {
                return parser.parse(reader);
            }
        });

        long ms = (System.nanoTime() - start) / 1_000_000;
        long memoryMb = (runtime.totalMemory() - runtime.freeMemory() - memoryBefore) / 1_000_000;
        System.out.printf("PERF parse %,d rows x %d curves: file %,d MB, %,d ms, ~%,d MB heap%n",
                rows, curves, Files.size(file) / 1_000_000, ms, memoryMb);

        assertEquals(curves + 1, log.curves().size());
        assertEquals(rows, log.values()[0].length);
    }

}
