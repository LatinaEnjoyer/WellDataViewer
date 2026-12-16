package app.project.welldataviewer.zone;

import app.project.welldataviewer.parser.csv.CsvParseException;
import app.project.welldataviewer.exception.ResourceNotFoundException;
import app.project.welldataviewer.well.WellRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ZoneServiceTest {

    private static final Long WELL_ID = 1L;

    @Mock
    private ZoneRepository zoneRepository;

    @Mock
    private WellRepository wellRepository;

    @InjectMocks
    private ZoneService zoneService;

    // Turns a string into a "file", so the tests do not need real files
    private static InputStream csv(String content) {
        return new ByteArrayInputStream(content.getBytes(StandardCharsets.UTF_8));
    }

    // saveAll returns the zones it receives, just like a real database would
    private void saveAllReturnsInput() {
        when(zoneRepository.saveAll(ArgumentMatchers.<Zone>anyList()))
                .thenAnswer(invocation -> invocation.getArgument(0));
    }

    // ---------- Valid files ----------

    @Test
    void importZonesFromCsv_savesAllZonesFromRealFile() throws IOException {
        when(wellRepository.existsById(WELL_ID)).thenReturn(true);
        saveAllReturnsInput();
        InputStream file = getClass().getResourceAsStream("/zones-example.csv");

        List<Zone> zones = zoneService.importZonesFromCsv(WELL_ID, file);

        assertEquals(3, zones.size());
        assertEquals("Sand A", zones.get(0).getName());
        assertEquals(1200.5, zones.get(0).getTopDepth());
        assertEquals(1250.0, zones.get(0).getBottomDepth());
        assertEquals(WELL_ID, zones.get(0).getWellId());
    }

    @Test
    void importZonesFromCsv_acceptsDanishFormat() throws IOException {
        when(wellRepository.existsById(WELL_ID)).thenReturn(true);
        saveAllReturnsInput();

        List<Zone> zones = zoneService.importZonesFromCsv(WELL_ID,
                csv("name;top;bottom\nSand A;1200,5;1250\n"));

        assertEquals(1, zones.size());
        assertEquals(1200.5, zones.get(0).getTopDepth());
    }

    // ---------- Validation of top < bottom ----------

    @Test
    void importZonesFromCsv_throwsWhenTopIsGreaterThanBottom() {
        when(wellRepository.existsById(WELL_ID)).thenReturn(true);

        CsvParseException exception = assertThrows(CsvParseException.class, () ->
                zoneService.importZonesFromCsv(WELL_ID,
                        csv("name,top,bottom\nSand A,1200,1250\nShale B,1300,1250\n")));

        assertEquals(3, exception.getLineNumber());
        assertTrue(exception.getMessage().contains("must be less than bottom"));
    }

    @Test
    void importZonesFromCsv_throwsWhenTopEqualsBottom() {
        when(wellRepository.existsById(WELL_ID)).thenReturn(true);

        CsvParseException exception = assertThrows(CsvParseException.class, () ->
                zoneService.importZonesFromCsv(WELL_ID, csv("name,top,bottom\nSand A,1250,1250\n")));

        assertEquals(2, exception.getLineNumber());
    }

    @Test
    void importZonesFromCsv_savesNothingWhenOneLineIsInvalid() {
        when(wellRepository.existsById(WELL_ID)).thenReturn(true);

        assertThrows(CsvParseException.class, () ->
                zoneService.importZonesFromCsv(WELL_ID,
                        csv("name,top,bottom\nSand A,1200,1250\nShale B,1300,1250\n")));

        verify(zoneRepository, never()).saveAll(any());
    }

    // ---------- Invalid file content ----------

    @Test
    void importZonesFromCsv_throwsWhenColumnIsMissing() {
        when(wellRepository.existsById(WELL_ID)).thenReturn(true);

        CsvParseException exception = assertThrows(CsvParseException.class, () ->
                zoneService.importZonesFromCsv(WELL_ID, csv("name,top\nSand A,1200\n")));

        assertTrue(exception.getMessage().contains("bottom"));
    }

    @Test
    void importZonesFromCsv_throwsWhenValueIsNotANumber() {
        when(wellRepository.existsById(WELL_ID)).thenReturn(true);

        CsvParseException exception = assertThrows(CsvParseException.class, () ->
                zoneService.importZonesFromCsv(WELL_ID, csv("name,top,bottom\nSand A,abc,1250\n")));

        assertEquals(2, exception.getLineNumber());
    }

    @Test
    void importZonesFromCsv_throwsWhenValueIsMissing() {
        when(wellRepository.existsById(WELL_ID)).thenReturn(true);

        CsvParseException exception = assertThrows(CsvParseException.class, () ->
                zoneService.importZonesFromCsv(WELL_ID, csv("name,top,bottom\nSand A,,1250\n")));

        assertEquals(2, exception.getLineNumber());
    }

    @Test
    void importZonesFromCsv_throwsWhenFileHasNoZones() {
        when(wellRepository.existsById(WELL_ID)).thenReturn(true);

        assertThrows(CsvParseException.class, () ->
                zoneService.importZonesFromCsv(WELL_ID, csv("name,top,bottom\n")));
    }

    // ---------- Well does not exist ----------

    @Test
    void importZonesFromCsv_throwsWhenWellDoesNotExist() {
        when(wellRepository.existsById(999L)).thenReturn(false);

        assertThrows(ResourceNotFoundException.class, () ->
                zoneService.importZonesFromCsv(999L, csv("name,top,bottom\nSand A,1200,1250\n")));

        verify(zoneRepository, never()).saveAll(any());
    }

    // ---------- addZone ----------

    @Test
    void addZone_throwsWhenTopIsGreaterThanBottom() {
        when(wellRepository.existsById(WELL_ID)).thenReturn(true);

        assertThrows(IllegalArgumentException.class, () ->
                zoneService.addZone(WELL_ID, "Sand A", 1300, 1250));

        verify(zoneRepository, never()).save(any());
    }

    @Test
    void addZone_savesZoneWhenValid() {
        when(wellRepository.existsById(WELL_ID)).thenReturn(true);
        when(zoneRepository.save(any(Zone.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Zone zone = zoneService.addZone(WELL_ID, "Sand A", 1200, 1250);

        assertEquals("Sand A", zone.getName());
        assertEquals(WELL_ID, zone.getWellId());
    }

    // ---------- Color ----------

    @Test
    void addZone_usesDefaultColorWhenColorIsMissing() {
        when(wellRepository.existsById(WELL_ID)).thenReturn(true);
        when(zoneRepository.save(any(Zone.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Zone zone = zoneService.addZone(WELL_ID, "Sand A", 1200, 1250);

        assertEquals(Zone.DEFAULT_COLOR, zone.getColor());
    }

    @Test
    void addZone_usesDefaultColorWhenColorIsBlank() {
        when(wellRepository.existsById(WELL_ID)).thenReturn(true);
        when(zoneRepository.save(any(Zone.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Zone zone = zoneService.addZone(WELL_ID, "Sand A", 1200, 1250, "  ");

        assertEquals(Zone.DEFAULT_COLOR, zone.getColor());
    }

    @Test
    void addZone_keepsOwnColor() {
        when(wellRepository.existsById(WELL_ID)).thenReturn(true);
        when(zoneRepository.save(any(Zone.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Zone zone = zoneService.addZone(WELL_ID, "Sand A", 1200, 1250, "#FF8800");

        assertEquals("#FF8800", zone.getColor());
    }

    @Test
    void addZone_throwsWhenColorIsInvalid() {
        when(wellRepository.existsById(WELL_ID)).thenReturn(true);

        assertThrows(IllegalArgumentException.class, () ->
                zoneService.addZone(WELL_ID, "Sand A", 1200, 1250, "orange"));

        verify(zoneRepository, never()).save(any());
    }

    @Test
    void importZonesFromCsv_usesDefaultColorWhenFileHasNoColorColumn() throws IOException {
        when(wellRepository.existsById(WELL_ID)).thenReturn(true);
        saveAllReturnsInput();

        List<Zone> zones = zoneService.importZonesFromCsv(WELL_ID, csv("name,top,bottom\nSand A,1200,1250\n"));

        assertEquals(Zone.DEFAULT_COLOR, zones.get(0).getColor());
    }

    @Test
    void importZonesFromCsv_readsColorAndFallsBackToDefaultForEmptyCell() throws IOException {
        when(wellRepository.existsById(WELL_ID)).thenReturn(true);
        saveAllReturnsInput();

        List<Zone> zones = zoneService.importZonesFromCsv(WELL_ID,
                csv("name,top,bottom,color\nSand A,1200,1250,#FFD700\nShale B,1250,1300,\n"));

        assertEquals("#FFD700", zones.get(0).getColor());
        assertEquals(Zone.DEFAULT_COLOR, zones.get(1).getColor());
    }

    @Test
    void importZonesFromCsv_throwsWhenColorIsInvalid() {
        when(wellRepository.existsById(WELL_ID)).thenReturn(true);

        CsvParseException exception = assertThrows(CsvParseException.class, () ->
                zoneService.importZonesFromCsv(WELL_ID, csv("name,top,bottom,color\nSand A,1200,1250,yellow\n")));

        assertEquals(2, exception.getLineNumber());
        verify(zoneRepository, never()).saveAll(any());
    }
}
