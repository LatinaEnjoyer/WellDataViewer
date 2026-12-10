package app.project.welldataviewer.curve;


import app.project.welldataviewer.dataset.Dataset;
import app.project.welldataviewer.dataset.DatasetType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;


import java.util.Arrays;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;


@ExtendWith(MockitoExtension.class)
class CurveServiceTest {

    @Mock
    CurveRepository curveRepository;
    @InjectMocks
    CurveService curveService;


    @Test
    void correctCrossPlotCreating(){
        //Arrange
        Dataset dataset = new Dataset(null, "test", DatasetType.LOG, "las", "test.las", "m",
                -999.25, Arrays.asList(100.0, 101.0, 102.0));
        Curve xCurve = new Curve(dataset, "GR", "API", null, Arrays.asList(50.0, 60.0, 70.0));
        Curve yCurve = new Curve(dataset, "RHOB", "g/cc", null, Arrays.asList(2.1, 2.2, 2.3));
        when(curveRepository.findByIdAndDataset_id(1L, 10L)).thenReturn(Optional.of(xCurve));
        when(curveRepository.findByIdAndDataset_id(2L, 10L)).thenReturn(Optional.of(yCurve));
        //Act
        CrossPlotDTO crossPlotInfo = curveService.matchCurvesForCrossPlot(1L, 2L, 10L);

        //Assert
        assertEquals("GR",crossPlotInfo.xMnemonic());
        assertEquals("RHOB",crossPlotInfo.yMnemonic());
        assertEquals("API",crossPlotInfo.xUnit());
        assertEquals("g/cc",crossPlotInfo.yUnit());
        assertEquals(Arrays.asList(50.0, 60.0, 70.0),crossPlotInfo.xAxis());
        assertEquals(Arrays.asList(2.1, 2.2, 2.3),crossPlotInfo.yAxis());
        assertEquals(Arrays.asList(100.0, 101.0, 102.0),crossPlotInfo.depths());
    }

    @Test
    void catchMissingValues(){
        //Arrange
        // -999.25 is left out including null
        Dataset dataset = new Dataset(null, "test", DatasetType.LOG, "las", "test.las", "m",
                -999.25, Arrays.asList(100.0, 101.0, 102.0, -999.25, 104.0));
        Curve xCurve = new Curve(dataset, "GR", "API", null, Arrays.asList(50.0, -999.25, 70.0, 85.0, 90.0));
        Curve yCurve = new Curve(dataset, "RHOB", "g/cc", null, Arrays.asList(2.1, 2.2, null, 2.4, 2.5));
        when(curveRepository.findByIdAndDataset_id(1L, 10L)).thenReturn(Optional.of(xCurve));
        when(curveRepository.findByIdAndDataset_id(2L, 10L)).thenReturn(Optional.of(yCurve));

        //Act
        CrossPlotDTO crossPlotInfo = curveService.matchCurvesForCrossPlot(1L, 2L, 10L);

        //Assert
        assertEquals(Arrays.asList(100.0, 104.0), crossPlotInfo.depths());
        assertEquals(Arrays.asList(2.1, 2.5), crossPlotInfo.yAxis());
        assertEquals(Arrays.asList(50.0, 90.0), crossPlotInfo.xAxis());
    }

}
