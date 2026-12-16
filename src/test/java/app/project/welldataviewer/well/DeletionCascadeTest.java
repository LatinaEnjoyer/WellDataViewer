package app.project.welldataviewer.well;

import app.project.welldataviewer.curve.CurveRepository;
import app.project.welldataviewer.curve.CurveService;
import app.project.welldataviewer.dataset.Dataset;
import app.project.welldataviewer.dataset.DatasetRepository;
import app.project.welldataviewer.dataset.DatasetService;
import app.project.welldataviewer.dataset.DepthRangeResolver;
import app.project.welldataviewer.importer.ParsedLogMapper;
import app.project.welldataviewer.surveypoint.SurveyPointService;
import app.project.welldataviewer.zone.ZoneRepository;
import app.project.welldataviewer.zone.ZoneService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DeletionCascadeTest {

    @Mock
    private WellRepository wellRepository;
    @Mock
    private DatasetRepository datasetRepository;
    @Mock
    private CurveRepository curveRepository;
    @Mock
    private ParsedLogMapper mapper;
    @Mock
    private SurveyPointService surveyPointService;
    @Mock
    private ZoneRepository zoneRepository;
    @Mock
    private ZoneService zoneService;
    @Mock
    private WellHeaderService wellHeaderService;
    @Mock
    private WellAttributeService wellAttributeService;

    private DatasetService datasetService;
    private WellService wellService;

    @BeforeEach
    void setUp() {
        CurveService curveService = new CurveService(curveRepository, mapper);
        datasetService = new DatasetService(
                datasetRepository, mapper, curveService, surveyPointService, new DepthRangeResolver(zoneRepository));
        wellService = new WellService(
                wellRepository, datasetRepository, zoneRepository, datasetService,
                zoneService, wellHeaderService, wellAttributeService);
    }

    @Test
    void deleteDataset_deletesCurvesBeforeDataset() {
        long datasetId = 2L;
        when(datasetRepository.existsById(datasetId)).thenReturn(true);

        datasetService.delete(datasetId);

        InOrder deletionOrder = inOrder(curveRepository, datasetRepository);
        deletionOrder.verify(curveRepository).deleteByDataset_Id(datasetId);
        deletionOrder.verify(datasetRepository).deleteById(datasetId);
        verifyNoInteractions(wellRepository);
    }

    @Test
    void deleteWell_deletesCurvesAndDatasetBeforeWell() {
        long wellId = 1L;
        long datasetId = 2L;
        Dataset dataset = mock(Dataset.class);
        when(dataset.getId()).thenReturn(datasetId);
        when(wellRepository.existsById(wellId)).thenReturn(true);
        when(datasetRepository.findByWell_Id(wellId)).thenReturn(List.of(dataset));

        wellService.delete(wellId);

        InOrder deletionOrder = inOrder(curveRepository, datasetRepository, wellRepository);
        deletionOrder.verify(curveRepository).deleteByDataset_Id(datasetId);
        deletionOrder.verify(datasetRepository).delete(dataset);
        deletionOrder.verify(wellRepository).deleteById(wellId);
    }
}
