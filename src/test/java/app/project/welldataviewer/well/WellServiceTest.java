package app.project.welldataviewer.well;

import app.project.welldataviewer.dataset.DatasetService;
import app.project.welldataviewer.zone.ZoneService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class WellServiceTest {

    @Mock
    private WellRepository wellRepository;

    @InjectMocks
    private WellService wellService;

    @Mock
    private WellHeaderService wellHeaderService;

    @Mock
    private WellAttributeService wellAttributeService;

    @Mock
    private DatasetService datasetService;

    @Mock
    private ZoneService zoneService;

    private final WellRequest request = new WellRequest(
            "testName",
            LocalDate.of(1967,12,12)
    );

    private final Well savedWell = new Well(
            request.name(),
            request.createdAt()
    );

    @Test
    void create_returnsWellResponse() {
        when(wellRepository.save(any(Well.class))).thenReturn(savedWell);

        WellResponse response = wellService.create(request);

        assertNotNull(response);
        assertEquals("testName", response.name());
        assertEquals(LocalDate.of(1967,12,12), response.createdAt());

        verify(wellRepository).save(any(Well.class));
    }

    @Test
    void update_changesName(){
        Well existingWell = new Well("oldName",LocalDate.of(2020,1,1));

        when(wellRepository.findById(1L)).thenReturn(Optional.of(existingWell));
        when(wellRepository.saveAndFlush(existingWell)).thenReturn(existingWell);

        WellResponse response = wellService.update(1L, new WellUpdateRequest("newName"));

        assertEquals("newName", response.name());
    }

    private static Well well(Long id, String name) {
        Well well = new Well();
        well.id = id;
        well.name = name;
        return well;
    }

    @Test
    void findAllWells_returnsIdAndName() {
        when(wellRepository.findAll()).thenReturn(List.of(well(1L, "A-12")));

        List<WellListResponse> result = wellService.findAllWells();

        assertEquals(List.of(new WellListResponse(1L, "A-12")), result);
        verify(wellRepository).findAll();
    }

    @Test
    void findAllWells_returnsAllWells() {
        when(wellRepository.findAll()).thenReturn(List.of(
                well(1L, "A-12"),
                well(2L, "B-7"),
                well(3L, "C-1")
        ));

        List<WellListResponse> result = wellService.findAllWells();

        assertEquals(3, result.size());
        assertEquals("A-12", result.get(0).name());
        assertEquals("B-7", result.get(1).name());
        assertEquals("C-1", result.get(2).name());
    }

    @Test
    void findAllWells_noWells_returnsEmptyList() {
        when(wellRepository.findAll()).thenReturn(List.of());

        List<WellListResponse> result = wellService.findAllWells();

        assertTrue(result.isEmpty());
    }
}
