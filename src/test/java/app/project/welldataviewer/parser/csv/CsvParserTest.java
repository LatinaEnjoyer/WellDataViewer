package app.project.welldataviewer.parser.csv;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CsvParserTest {

    // Laver en tekst om til en "fil", så testene ikke behøver rigtige filer
    private static InputStream csv(String content) {
        return new ByteArrayInputStream(content.getBytes(StandardCharsets.UTF_8));
    }

    @Test
    void parsesDanishFormat() throws IOException {
        CsvTable table = CsvParser.parse(csv("Dybde;GR\n1200,5;45,2\n1201;\n"));

        assertThat(table.headers()).containsExactly("Dybde", "GR");
        assertThat(table.rows()).hasSize(2);
        assertThat(table.rows().get(0).getRequiredDouble("dybde")).isEqualTo(1200.5);
        assertThat(table.rows().get(0).getDouble("GR")).isEqualTo(45.2);
        assertThat(table.rows().get(1).getDouble("GR")).isNull();
    }

    @Test
    void parsesEnglishFormat() throws IOException {
        CsvTable table = CsvParser.parse(csv("Depth,GR\n1200.5,45.2\n"));

        assertThat(table.rows().get(0).getRequiredDouble("Depth")).isEqualTo(1200.5);
        assertThat(table.rows().get(0).getDouble("GR")).isEqualTo(45.2);
    }

    @Test
    void parsesSurveyWithUnitsLine() throws IOException {
        CsvTable table = CsvParser.parse(csv(
                "Measured Depth;Inclination;Azimuth\n"
                        + "Feet;Degree;Degree\n"
                        + "0;0;0\n"
                        + "660;1.71;189.91\n"));

        assertThat(table.hasUnits()).isTrue();
        assertThat(table.unitOf("measured depth")).isEqualTo("Feet");
        assertThat(table.rows()).hasSize(2);
        assertThat(table.rows().get(1).getRequiredDouble("Measured Depth")).isEqualTo(660.0);
        assertThat(table.rows().get(1).getDouble("Inclination")).isEqualTo(1.71);
        assertThat(table.rows().get(1).getLineNumber()).isEqualTo(4);
    }

    @Test
    void fileWithoutUnitsLineHasNoUnits() throws IOException {
        CsvTable table = CsvParser.parse(csv("name;top;bottom\nSand A;1200;1250\n"));

        assertThat(table.hasUnits()).isFalse();
        assertThat(table.rows()).hasSize(1);
    }

    @Test
    void handlesBomAndBlankLines() throws IOException {
        CsvTable table = CsvParser.parse(csv("\uFEFFname;top\n\nSand;1200\n"));

        assertThat(table.headers()).containsExactly("name", "top");
        assertThat(table.rows()).hasSize(1);
        assertThat(table.rows().get(0).getLineNumber()).isEqualTo(3);
    }

    @Test
    void reportsLineNumberForInvalidNumber() throws IOException {
        CsvTable table = CsvParser.parse(csv("name;top\nSand;1200\nShale;abc\n"));

        assertThatThrownBy(() -> table.rows().get(1).getRequiredDouble("top"))
                .isInstanceOf(CsvParseException.class)
                .hasMessageContaining("Line 3");
    }

    @Test
    void rejectsWrongNumberOfColumns() {
        assertThatThrownBy(() -> CsvParser.parse(csv("name;top\nSand;1200;9999\n")))
                .isInstanceOf(CsvParseException.class)
                .hasMessageContaining("Line 2");
    }

    @Test
    void rejectsMissingColumn() throws IOException {
        CsvTable table = CsvParser.parse(csv("name;top\nSand;1200\n"));

        assertThatThrownBy(() -> table.requireColumns("name", "top", "bottom"))
                .isInstanceOf(CsvParseException.class)
                .hasMessageContaining("bottom");
    }

    @Test
    void parsesRealSurveyFile() throws IOException {
        InputStream file = getClass().getResourceAsStream("/csv/RIGS-1_survey.csv");

        CsvTable table = CsvParser.parse(file);

        assertThat(table.headers()).hasSize(9);
        assertThat(table.unitOf("Measured Depth")).isEqualTo("Feet");
        assertThat(table.unitOf("Easting")).isEqualTo("Meter");
        assertThat(table.rows()).hasSize(102);
        assertThat(table.rows().get(0).getRequiredDouble("TVD_MSL")).isEqualTo(-130.0);
        assertThat(table.rows().get(101).getRequiredDouble("Measured Depth")).isEqualTo(10136.0);
    }
}