package app.project.welldataviewer.well;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;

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

    private final WellRequest request = new WellRequest(
            "testName",
            "testUwi",
            LocalDate.of(1967,12,12),
            "testCountry",
            "testLocation"
    );

    private final Well savedWell = new Well(
            request.name(),
            request.uwi(),
            request.createdAt(),
            request.country(),
            request.location()
    );

    @Test
    void create_returnsWellResponse() {
        when(wellRepository.save(any(Well.class))).thenReturn(savedWell);

        WellResponse response = wellService.create(request);

        assertNotNull(response);
        assertEquals("testName", response.name());
        assertEquals("testUwi", response.uwi());
        assertEquals(LocalDate.of(1967,12,12), response.createdAt());
        assertEquals("testCountry", response.country());
        assertEquals("testLocation", response.location());

        verify(wellRepository).save(any(Well.class));
    }
}
