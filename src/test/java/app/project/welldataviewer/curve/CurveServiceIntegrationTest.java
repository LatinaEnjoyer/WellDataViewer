package app.project.welldataviewer.curve;

import static org.junit.jupiter.api.Assertions.assertEquals;
import app.project.welldataviewer.dataset.Dataset;
import app.project.welldataviewer.dataset.DatasetRepository;
import app.project.welldataviewer.dataset.DatasetType;
import app.project.welldataviewer.well.Well;
import app.project.welldataviewer.well.WellRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;

@SpringBootTest
@Transactional
class CurveServiceIntegrationTest {

    @Autowired
    CurveService curveService;
    @Autowired
    CurveRepository curveRepository;
    @Autowired
    DatasetRepository datasetRepository;
    @Autowired
    WellRepository wellRepository;
    @Autowired
    EntityManager entityManager;

    @Test
    void matchCurvesForCrossPlotTest() {
        // Arrange
        Well well = new Well();
        ReflectionTestUtils.setField(well, "name", "TEST-WELL-1");
        wellRepository.save(well);

        Dataset dataset = new Dataset(well, "test", DatasetType.LOG, "las", "test.las", "m",
                -999.25, Arrays.asList(100.0, 101.0, 102.0));
        datasetRepository.save(dataset);

        Curve xCurve = new Curve(dataset, "GR", "API", null, Arrays.asList(50.0, null, 70.0));
        Curve yCurve = new Curve(dataset, "RHOB", "g/cc", null, Arrays.asList(2.1, 2.2, 2.3));
        curveRepository.save(xCurve);
        curveRepository.save(yCurve);

        entityManager.flush();
        entityManager.clear();

        //Act
        CrossPlotDTO crossPlotInfo = curveService.matchCurvesForCrossPlot(xCurve.getId(), yCurve.getId(), dataset.getId());

        //Assert
        assertEquals(Arrays.asList(100.0, 102.0),crossPlotInfo.depths());
        assertEquals(Arrays.asList(50.0, 70.0),crossPlotInfo.xAxis());
        assertEquals(Arrays.asList(2.1, 2.3),crossPlotInfo.yAxis());
    }
}
