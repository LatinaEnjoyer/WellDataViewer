package app.project.welldataviewer.importer;

import app.project.welldataviewer.parser.HeaderItem;
import app.project.welldataviewer.parser.LogParseException;
import app.project.welldataviewer.parser.ParsedLog;
import app.project.welldataviewer.parser.csv.CsvParseException;
import app.project.welldataviewer.parser.csv.CsvParser;
import app.project.welldataviewer.parser.csv.CsvTable;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CsvLogConverterTest {

    private final CsvLogConverter converter = new CsvLogConverter();

    // Parses a string as if it was an uploaded CSV file
    private static CsvTable table(String content) throws IOException {
        InputStream in = new ByteArrayInputStream(content.getBytes(StandardCharsets.UTF_8));
        return CsvParser.parse(in);
    }

    private static List<String> mnemonics(ParsedLog log) {
        return log.curves().stream().map(HeaderItem::mnemonic).toList();
    }

    // ---------- Danish and English format ----------

    @Test
    void toParsedLog_convertsDanishFormat() throws IOException {
        CsvTable table = table("Dybde;GR;RHOB\nm;API;g/cc\n1200,5;45,2;2,31\n1201;46;2,4\n");

        ParsedLog log = converter.toParsedLog(table, "Dybde");

        assertEquals(List.of("Dybde", "GR", "RHOB"), mnemonics(log));
        assertEquals("m", log.curves().get(0).unit());
        assertEquals("g/cc", log.curves().get(2).unit());
        assertEquals(1200.5, log.values()[0][0]);
        assertEquals(45.2, log.values()[1][0]);
        assertEquals(2.31, log.values()[2][0]);
        assertEquals(2, log.values()[0].length);
    }

    @Test
    void toParsedLog_convertsEnglishFormat() throws IOException {
        CsvTable table = table("Depth,GR\n1200.5,45.2\n1201,46\n");

        ParsedLog log = converter.toParsedLog(table, "Depth");

        assertEquals(List.of("Depth", "GR"), mnemonics(log));
        assertNull(log.curves().get(0).unit());
        assertEquals(1200.5, log.values()[0][0]);
        assertEquals(45.2, log.values()[1][0]);
    }

    @Test
    void toParsedLog_convertsRealSurveyFile() throws IOException {
        CsvTable table = CsvParser.parse(getClass().getResourceAsStream("/csv/RIGS-1_survey.csv"));

        ParsedLog log = converter.toParsedLog(table, "Measured Depth");

        assertEquals(9, log.curves().size());
        assertEquals("Measured Depth", log.curves().get(0).mnemonic());
        assertEquals("Feet", log.curves().get(0).unit());
        assertEquals(102, log.values()[0].length);
        assertEquals(10136.0, log.values()[0][101]);
    }

    // ---------- Depth column ----------

    @Test
    void toParsedLog_movesChosenDepthColumnFirst() throws IOException {
        CsvTable table = table("GR,Depth,RHOB\n45,1200,2.3\n");

        ParsedLog log = converter.toParsedLog(table, "depth");

        assertEquals(List.of("Depth", "GR", "RHOB"), mnemonics(log));
        assertEquals(1200.0, log.values()[0][0]);
        assertEquals(45.0, log.values()[1][0]);
        assertEquals(2.3, log.values()[2][0]);
    }

    @Test
    void toParsedLog_turnsEmptyCellIntoNaN() throws IOException {
        CsvTable table = table("Depth,GR\n1200,\n1201,46\n");

        ParsedLog log = converter.toParsedLog(table, "Depth");

        assertTrue(Double.isNaN(log.values()[1][0]));
        assertEquals(46.0, log.values()[1][1]);
    }

    // ---------- Errors ----------

    @Test
    void toParsedLog_throwsWhenDepthValueIsMissing() throws IOException {
        CsvTable table = table("Depth,GR\n1200,45\n,50\n");

        CsvParseException exception = assertThrows(CsvParseException.class,
                () -> converter.toParsedLog(table, "Depth"));

        assertEquals(3, exception.getLineNumber());
    }

    @Test
    void toParsedLog_throwsWhenNoDepthColumnIsChosen() throws IOException {
        CsvTable table = table("Depth,GR\n1200,45\n");

        assertThrows(LogParseException.class, () -> converter.toParsedLog(table, null));
        assertThrows(LogParseException.class, () -> converter.toParsedLog(table, " "));
    }

    @Test
    void toParsedLog_throwsWhenDepthColumnDoesNotExist() throws IOException {
        CsvTable table = table("Depth,GR\n1200,45\n");

        CsvParseException exception = assertThrows(CsvParseException.class,
                () -> converter.toParsedLog(table, "MD"));

        assertTrue(exception.getMessage().contains("MD"));
    }
}
