package app.project.welldataviewer.well;

import app.project.welldataviewer.dataset.DatasetService;
import app.project.welldataviewer.zone.ZoneService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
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

    @Test
    void delete_removesWellAndItsData() {
        when(wellRepository.existsById(1L)).thenReturn(true);

        wellService.delete(1L);

        verify(datasetService).deleteDatasetsForWell(1L);
        verify(wellAttributeService).deleteForWell(1L);
        verify(wellHeaderService).deleteForWell(1L);
        verify(zoneService).deleteZonesForWell(1L);
        verify(wellRepository).deleteById(1L);
    }
}
