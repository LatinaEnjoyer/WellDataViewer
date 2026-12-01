package app.project.welldataviewer.parser;


import org.junit.jupiter.api.Test;

import java.io.StringReader;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class LasSectionParserTest {
    private final LasSectionParser parser = new LasSectionParser();

    @Test
    void splitsLinesIntoSections() {
        LasSections sections = parser.parse(new StringReader("""
            ~V
             VERS. 2.0 : version
            ~W
             STRT.FT 7950.0 : Start depth
            ~C
             DEPT.FT : depth
             GR  .GAPI : gamma
            ~P
             BHT.DEGF 214 : temp
            ~A
             -999.2500    -999.2500
             -999.2500    -999.2500
             460.5000
            """));

        assertAll(
                () -> assertEquals(List.of(new NumberedLine(2, " VERS. 2.0 : version")), sections.version(), "version"),
                () -> assertEquals(List.of(new NumberedLine(4, " STRT.FT 7950.0 : Start depth")), sections.well(), "well"),
                () -> assertEquals(List.of(new NumberedLine(6, " DEPT.FT : depth"),
                        new NumberedLine(7, " GR  .GAPI : gamma")), sections.curves(), "curves"),
                () -> assertEquals(List.of(new NumberedLine(9, " BHT.DEGF 214 : temp")), sections.parameters(), "parameters"),
                () -> assertEquals(3, sections.data().size(), "data")
        );
    }
}
