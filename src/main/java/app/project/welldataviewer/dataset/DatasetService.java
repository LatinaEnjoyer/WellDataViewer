package app.project.welldataviewer.dataset;

import app.project.welldataviewer.curve.CurveService;
import app.project.welldataviewer.exception.ResourceNotFoundException;
import app.project.welldataviewer.importer.ParsedLogMapper;
import app.project.welldataviewer.surveypoint.SurveyPointService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class DatasetService {

    private final DatasetRepository datasetRepository;
    private final ParsedLogMapper mapper;
    private final CurveService curveService;
    private final SurveyPointService surveyPointService;

    @Autowired
    public DatasetService(DatasetRepository datasetRepository, ParsedLogMapper mapper, CurveService curveService, SurveyPointService surveyPointService) {
        this.datasetRepository = datasetRepository;
        this.mapper = mapper;
        this.curveService = curveService;
        this.surveyPointService = surveyPointService;
    }

    public Dataset createDataset(DatasetRequest request) {
        Dataset newDataset = mapper.toDataset(request.log(), request.well(), request.type(), request.fileName());
        return datasetRepository.save(newDataset);
    }

    @Transactional
    public void delete(Long id) {
        if (!datasetRepository.existsById(id)) {
            throw new ResourceNotFoundException("Dataset with id " + id + " not found");
        }
        curveService.deleteCurvesForDataset(id);
        surveyPointService.deleteSurveyPointsForDataset(id);
        datasetRepository.deleteById(id);
    }

    // Called when a well is deleted
    @Transactional
    public void deleteDatasetsForWell(Long wellId) {
        for (Dataset dataset : datasetRepository.findByWell_Id(wellId)) {
            curveService.deleteCurvesForDataset(dataset.getId());
            surveyPointService.deleteSurveyPointsForDataset(dataset.getId());
            datasetRepository.delete(dataset);
        }
    }
    @Transactional(readOnly = true)
    public List<DatasetSummaryDTO> findByWell(Long wellId) {
        return datasetRepository.findByWell_Id(wellId).stream()
                .map(dataset -> new DatasetSummaryDTO(dataset.getId(), dataset.getName(), dataset.getType(),
                        dataset.getDepthUnit(), dataset.getSampleCount()))
                .toList();
    }

    @Transactional(readOnly = true)
    public DatasetCurvesDTO findCurves(Long datasetId) {
        Dataset dataset = datasetRepository.findById(datasetId)
                .orElseThrow(() -> new ResourceNotFoundException("Dataset with id " + datasetId + " not found"));
        return new DatasetCurvesDTO(dataset.getId(), dataset.getDepthUnit(), dataset.getNullValue(),
                dataset.getDepths(), curveService.findCurveData(datasetId));
    }
}
