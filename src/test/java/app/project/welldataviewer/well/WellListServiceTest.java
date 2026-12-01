package app.project.welldataviewer.well;

import app.project.welldataviewer.field.Field;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class WellListServiceTest {

    @Mock
    private WellRepository wellRepository;

    @InjectMocks
    private WellListService wellListService;

    @Test
    void findAllWells_returnsNameAndFieldName() {
        Field field = mock(Field.class);
        when(field.getName()).thenReturn("Johan Sverdrup");

        Well well = new Well("A-12", null);
        well.id = 1L;
        well.field = field;
        when(wellRepository.findAll()).thenReturn(List.of(well));

        List<WellListResponse> result = wellListService.findAllWells();

        assertEquals(List.of(new WellListResponse(1L, "A-12", "Johan Sverdrup")), result);
    }

    @Test
    void findAllWells_wellWithoutField_returnsNullFieldName() {
        Well well = new Well("B-7", null);
        well.id = 2L;
        when(wellRepository.findAll()).thenReturn(List.of(well));

        List<WellListResponse> result = wellListService.findAllWells();

        assertEquals(List.of(new WellListResponse(2L, "B-7", null)), result);
    }

    @Test
    void findAllWells_noWells_returnsEmptyList() {
        when(wellRepository.findAll()).thenReturn(List.of());

        List<WellListResponse> result = wellListService.findAllWells();

        assertTrue(result.isEmpty());
    }
}