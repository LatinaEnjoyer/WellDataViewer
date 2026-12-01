package app.project.welldataviewer.parser.las;


import app.project.welldataviewer.parser.HeaderItem;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

public class LasHeaderLineParserTest {

    private final LasHeaderLineParser parser = new LasHeaderLineParser();

    @ParameterizedTest
    @CsvSource(delimiter = '|', value ={
            //edge cases til test fra LAS filer
            "' STRT .FT         7950.0000 : Start depth' | STRT | FT | 7950.0000 | Start depth",
            "LOC  .      BLOCK A-26 (SYNTHETIC) : Location | LOC | '' | BLOCK A-26 (SYNTHETIC) | Location",
            "RHOB .G/C3                 : Bulk Density | RHOB | G/C3 | '' | Bulk Density",
            "GR       .(G)API      UNKNOWN        : GR:UNKNOWN:r1:MAIN:v1 | GR | (G)API | UNKNOWN | GR:UNKNOWN:r1:MAIN:v1",
            "DATE        .                                             UNKNOWN :LOG DATE | DATE | '' | UNKNOWN | LOG DATE",
            "VERS. 2.0 : CWLS Log ASCII Standard - version 2.0 | VERS | '' | 2.0 | CWLS Log ASCII Standard - version 2.0",
            "WELL .        RRS-SYN-0001: WELL | WELL | '' | RRS-SYN-0001 | WELL",
            "MD         .feet             0-0-0-0      :1 Measured depth b.KB | MD | feet | 0-0-0-0 | 1 Measured depth b.KB",
    })

    void parsesHeaderLine(String line, String mnemonic, String unit, String value, String description){
        HeaderItem item = parser.parse(line,1);

        //assertAll sikre vi får svar fra alle hvis en af dem fejler før de andre.
        assertAll(
                () -> assertEquals(mnemonic, item.mnemonic(), "mnemonic"),
                () -> assertEquals(unit, item.unit(), "unit"),
                () -> assertEquals(value, item.value(), "value"),
                () -> assertEquals(description, item.description(), "description")
        );
    }
    @Test
    void throwsWithLineNumberWhenLineHasNoDot() {
        LasParseException ex = assertThrows(LasParseException.class,
                () -> parser.parse("NO DOT HERE : x", 42));
        assertEquals(42, ex.getLineNumber());
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   "})
    void throwsOnEmptyLine(String line) {
        LasParseException ex = assertThrows(LasParseException.class,
                () -> parser.parse(line, 7));
        assertEquals(7, ex.getLineNumber());
    }

}
