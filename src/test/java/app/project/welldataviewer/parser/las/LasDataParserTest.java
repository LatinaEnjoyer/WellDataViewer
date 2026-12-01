package app.project.welldataviewer.parser.las;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class LasDataParserTest {
    private final LasDataParser parser = new LasDataParser();

    @Test
    void parsesUnwrappedRows() {
        List<NumberedLine> lines = List.of(
                new NumberedLine(10, "7950.0  106.7"),
                new NumberedLine(11, "7950.5  102.1"),
                new NumberedLine(12, "7951.0  101.6"));
        double[][] values = parser.parse(lines, 2, -999.25);

        assertEquals(2, values.length);
        assertArrayEquals(new double[]{7950.0, 7950.5, 7951.0}, values[0], 1e-9);
        assertArrayEquals(new double[]{106.7, 102.1, 101.6}, values[1], 1e-9);  // GR column correct?

    }

    @Test
    void parsesWrappedRows() {
        List<NumberedLine> lines = List.of(
                new NumberedLine(10, "7950.0"),
                new NumberedLine(11, "106.7"),
                new NumberedLine(12, "7950.5  102.1  7951.0"),
                new NumberedLine(13, "101.6"));
        double[][] values = parser.parse(lines, 2, -999.25);

        assertEquals(2, values.length);
        assertArrayEquals(new double[]{7950.0, 7950.5, 7951.0}, values[0], 1e-9);
        assertArrayEquals(new double[]{106.7, 102.1, 101.6}, values[1], 1e-9);  // GR column correct?

    }

    @Test
    void parsesNullValueRows() {
        List<NumberedLine> lines = List.of(
                new NumberedLine(10, "7950.0"),
                new NumberedLine(11, "106.7"),
                new NumberedLine(12, "7950.5  -999.2500  7951.0"),
                new NumberedLine(13, "101.6"));
        double[][] values = parser.parse(lines, 2, -999.25);
        assertTrue(Double.isNaN(values[1][1]), "null value should become NaN");
        assertEquals(106.7, values[1][0], 1e-9);
    }

    @Test
    void throwsExceptionOnWrongCount() {
        List<NumberedLine> lines = List.of(
                new NumberedLine(10, "7149.5  107.8"),
                new NumberedLine(11, "7950.0  103.7"),
                new NumberedLine(12, "8950.5  103.7"),
                new NumberedLine(13, "7951.0"));

        LasParseException ex = assertThrows(LasParseException.class,
                () -> parser.parse(lines, 2, -999.25));
        assertEquals(13, ex.getLineNumber());
    }

    @Test
    void throwsExceptionOnLetterInput() {
        List<NumberedLine> lines = List.of(
                new NumberedLine(10, "7149.5  107.8"),
                new NumberedLine(11, "7950.0  abc"),
                new NumberedLine(12, "8950.5  103.7"),
                new NumberedLine(13, "7951.0  106.7"));

        LasParseException ex = assertThrows(LasParseException.class,
                () -> parser.parse(lines, 2, -999.25));
        assertEquals(11, ex.getLineNumber());
    }

    @Test
    void emptyDataGivesEmptyCurves() {
        double[][] values = parser.parse(List.of(), 2, -999.25);

        assertEquals(2, values.length);
        assertEquals(0, values[0].length);
        assertEquals(0, values[1].length);
    }
}

