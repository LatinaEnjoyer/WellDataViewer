package app.project.welldataviewer.parser.las;


import org.junit.jupiter.api.Test;

import java.io.StringReader;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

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

    @Test
    void keepsOriginalLineNumbers(){
        LasSections sections = parser.parse(new StringReader("""
            ~V
             VERS. 2.0 : version
            ~W
             STRT.FT 7950.0 : Start depth
             #------------------------
            ~C
             DEPT.FT : depth
             GR  .GAPI : gamma
             #------------------------
            ~P
            
             BHT.DEGF 214 : temp
            ~A
            
             -999.2500    -999.2500
             -999.2500    -999.2500
             460.5000
             """));
        assertAll(
                () -> assertEquals(2,  sections.version().get(0).lineNumber(), "VERS"),
                () -> assertEquals(4,  sections.well().get(0).lineNumber(), "STRT"),
                () -> assertEquals(7,  sections.curves().get(0).lineNumber(), "DEPT"),
                () -> assertEquals(12, sections.parameters().get(0).lineNumber(), "BHT"),
                () -> assertEquals(15, sections.data().get(0).lineNumber(), "first data line")
        );
    }

    @Test
    void skipsCommentsAndBlanks(){
        LasSections sections = parser.parse(new StringReader("""
                #   Interpreter : IMJ
                #
                #---------------------------------------------
                ~VERSION INFORMATION
                VERS. 2.0 : version 2.0
                ~WELL INFORMATION
                #MNEMONIC   .UNIT           VALUE :DESCRIPTION
                #---------------------------------------------
                STRT  .FT  459.5000 :START DEPTH
                STOP  .FT  10092.0000 :STOP DEPTH
                ~CURVE INFORMATION
                #MNEMONIC.UNIT        API CODE       : CURVE DESCRIPTION
                #---------------------------------------------
                DEPTH    .FT  : Measured Depth
                BS       .IN  UNKNOWN: BS:UNKNOWN:r1:MAIN:v1
                ~P
            
                BHT.DEGF 214 : temp
                ~A
                
                459.5000
                -999.2500    -999.2500    -999.2500
                """));
        assertAll(
                () -> assertEquals(1,  sections.version().size(), "~V size"),
                () -> assertEquals(2,  sections.well().size(), "~W size"),
                () -> assertEquals(2,  sections.curves().size(), "~C size"),
                () -> assertEquals(1, sections.parameters().size(), "~P size"),
                () -> assertEquals(2, sections.data().size(), "~A size")
        );
    }
    @Test
    void sectionsDefinedByFirstLetter(){
        LasSections sections = parser.parse(new StringReader("""
                ~Version Information Section
                VERS. 2.0 : version
                ~Well Information Section
                STRT.feet 0.0 : Start Depth
                ~Curve Information Section
                MD .feet : Measured depth
                ~Parameter Information Section
                BHT.DEGF 214 : temp
                ~A  MD
                0.0000
                """));
        assertAll(
                () -> assertEquals(1,  sections.version().size(), "~V size"),
                () -> assertEquals(1,  sections.well().size(), "~W size"),
                () -> assertEquals(1,  sections.curves().size(), "~C size"),
                () -> assertEquals(1, sections.parameters().size(), "~P size"),
                () -> assertEquals(1, sections.data().size(), "~A size")
        );
    }
    @Test
    void blankParameterSectionEqualsEmpty(){
        LasSections sections = parser.parse(new StringReader("""
                ~Version Information Section
                VERS. 2.0 : version
                ~Well Information Section
                STRT.feet 0.0 : Start Depth
                ~Curve Information Section
                MD .feet : Measured depth
                ~P
                ~A
                459.5000
                -999.2500    -999.2500    -999.2500
                459.5000
                """));
        assertTrue(sections.parameters().isEmpty(), "~P should be empty");
    }
    @Test
    void otherSectionReturnsOneString(){
        LasSections sections = parser.parse(new StringReader("""
                ~Version Information Section
                VERS. 2.0 : version
                ~Well Information Section
                STRT.feet 0.0 : Start Depth
                ~Curve Information Section
                MD .feet : Measured depth
                ~P
                ~OTHER
                 SYNTHETIC TEST WELL.
                 Download: https://example.com/file.las
                ~A
                459.5000
                -999.2500    -999.2500    -999.2500
                459.5000
                """));
        assertEquals("SYNTHETIC TEST WELL.\n" +
                "Download: https://example.com/file.las",
                sections.other(),"~O returns one string");
    }
    @Test
    void missingDataSectionThrowsException(){
        LasParseException ex = assertThrows(LasParseException.class,
                () -> parser.parse(new StringReader("""
                    ~V
                    VERS. 2.0 : version
                    ~W
                    STRT.FT 0.0 : start
                    ~C
                    DEPT.FT : depth
                    """)));
        assertTrue(ex.getMessage().contains("~A"), "message should mention ~A");
    }
    @Test
    void textBeforeFirstSection(){
        LasParseException ex = assertThrows(LasParseException.class,
                () -> parser.parse(new StringReader("""
                    INFORMATION
                    ~V
                    VERS. 2.0 : version
                    ~W
                    STRT.FT 0.0 : start
                    ~C
                    DEPT.FT : depth
                    ~A
                    459.5000
                    """)));
        assertEquals(1,ex.getLineNumber(), "Error should contain line 1");
    }
}
