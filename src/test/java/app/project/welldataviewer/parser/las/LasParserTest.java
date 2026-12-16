package app.project.welldataviewer.parser.las;

import app.project.welldataviewer.parser.ParsedLog;
import org.junit.jupiter.api.Test;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

public class LasParserTest {
    private final LasParser parser = new LasParser();

    private ParsedLog parseFile(String fileName) {
        Reader reader = new InputStreamReader(
                getClass().getResourceAsStream("/las/" + fileName),
                StandardCharsets.UTF_8);
        return parser.parse(reader);
    }

    @Test
    void parsesSyntheticWell() {
        ParsedLog log = parseFile("RRS-SYN-0006.las");
        double[] depths = log.values()[0];

        assertEquals(12,log.curves().size());
        assertEquals(7950.0,log.values()[0][0]);
        assertEquals(8950.0, depths[depths.length - 1], 1e-9);
        assertEquals(2001,log.values()[0].length);

    }
    @Test
    void parsesWrappedWellData() {
        ParsedLog log = parseFile("rigs-1-wrapped-sample.las");
        int rows = log.values()[0].length;

        assertEquals(2, rows);
        assertEquals(25, log.curves().size());
        assertEquals(25, log.values().length);
        for (double[] curve : log.values()){
            assertEquals(rows,curve.length);
        }
        //checking first depth value
        assertEquals(459.5, log.values()[0][0], 1e-9);
        assertEquals(460.0, log.values()[0][1], 1e-9);
    }
    @Test
    void parsesSurveyWellData() {
        ParsedLog log = parseFile("rigs-1_dev_version_1.0.las");

        assertEquals(6, log.curves().size());
        assertEquals(6, log.values().length);
        assertEquals("MD",log.curves().get(0).mnemonic());
        //Arrange depth
        double[] depths = log.values()[0];
        //check first and last depth
        assertEquals(0.0, depths[0], 1e-9);
        assertEquals(10135.99, depths[depths.length - 1], 1e-9);
    }
    @Test
    void parsesNullValuesInWell() {
        ParsedLog log = parseFile("RRS-SYN-0006.las");
        double[] msfl = log.values()[11];
        assertTrue(Double.isNaN(msfl[0]), "MSFL row 0 should be NaN");
        assertEquals(3.5535, msfl[161], 1e-9);
    }
    @Test
    void lasVersion3ThrowsException() {
        LasParseException ex = assertThrows(LasParseException.class, () ->
                parseFile("GAEA_Sample_Digitized_Geophysical_Log.las"));
        // sample LAS 3.0 file used
        assertTrue(ex.getMessage().contains("3.0"));
    }
    @Test
    void missingDataSectionThrowsException() {
        LasParseException ex = assertThrows(LasParseException.class,
                () -> parser.parse(new StringReader("""
                    ~V
                    VERS. 2.0 : version
                    ~W
                    STRT.FT 0.0 : start
                    NULL.  -999.25 : null
                    ~C
                    DEPT.FT : depth
                    """)));
        assertTrue(ex.getMessage().contains("~A"));
    }
    @Test
    void missingVersionValueThrowsException() {
        LasParseException ex = assertThrows(LasParseException.class,
                () -> parser.parse(new StringReader("""
                    ~V
                    WRAP. NO : one line
                    ~W
                    STRT.FT 0.0 : start
                    NULL.  -999.25 : null
                    ~C
                    DEPT.FT : depth
                    ~A
                    """)));
        assertTrue(ex.getMessage().contains("VERS"));
    }
    @Test
    void brokenDataValueThrowsExceptionWithLineNumber() {
        // broken-data-line.las is a valid LAS 2.0 header, but line 20 has "9O.1000" (letter O, not zero)
        LasParseException ex = assertThrows(LasParseException.class,
                () -> parseFile("broken-data-line.las"));

        assertEquals(20, ex.getLineNumber());
        assertTrue(ex.getMessage().startsWith("line 20:"), ex.getMessage());
        assertTrue(ex.getMessage().contains("9O.1000"), ex.getMessage());
    }

}
