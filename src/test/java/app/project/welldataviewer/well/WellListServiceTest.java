package app.project.welldataviewer.well;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class WellListServiceTest {

    @Mock
    private WellRepository wellRepository;

    @InjectMocks
    private WellListService wellListService;

    private static Well well(Long id, String name) {
        Well well = new Well();
        well.id = id;
        well.name = name;
        return well;
    }

    @Test
    void findAllWells_returnsIdAndName() {
        when(wellRepository.findAll()).thenReturn(List.of(well(1L, "A-12")));

        List<WellListResponse> result = wellListService.findAllWells();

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

        List<WellListResponse> result = wellListService.findAllWells();

        assertEquals(3, result.size());
        assertEquals("A-12", result.get(0).name());
        assertEquals("B-7", result.get(1).name());
        assertEquals("C-1", result.get(2).name());
    }

    @Test
    void findAllWells_noWells_returnsEmptyList() {
        when(wellRepository.findAll()).thenReturn(List.of());

        List<WellListResponse> result = wellListService.findAllWells();

        assertTrue(result.isEmpty());
    }
}