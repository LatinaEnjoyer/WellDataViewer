package app.project.welldataviewer.dataset;

import app.project.welldataviewer.curve.CurveDataDTO;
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
    private final DepthRangeResolver depthRangeResolver;

    @Autowired
    public DatasetService(DatasetRepository datasetRepository, ParsedLogMapper mapper, CurveService curveService, SurveyPointService surveyPointService, DepthRangeResolver depthRangeResolver) {
        this.datasetRepository = datasetRepository;
        this.mapper = mapper;
        this.curveService = curveService;
        this.surveyPointService = surveyPointService;
        this.depthRangeResolver = depthRangeResolver;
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

    // Turns from/to or zoneId into a DepthRange for the given dataset, e.g. for the crossplot
    @Transactional(readOnly = true)
    public DepthRange resolveRange(Long datasetId, Double from, Double to, Long zoneId) {
        Dataset dataset = datasetRepository.findById(datasetId)
                .orElseThrow(() -> new ResourceNotFoundException("Dataset with id " + datasetId + " not found"));
        return depthRangeResolver.resolve(dataset, from, to, zoneId);
    }

    // from/to or zoneId limit the result to a depth interval. Without them, all depths are returned.
    @Transactional(readOnly = true)
    public DatasetCurvesDTO findCurves(Long datasetId, Double from, Double to, Long zoneId) {
        Dataset dataset = datasetRepository.findById(datasetId)
                .orElseThrow(() -> new ResourceNotFoundException("Dataset with id " + datasetId + " not found"));
        DepthRange range = depthRangeResolver.resolve(dataset, from, to, zoneId);
        List<CurveDataDTO> curves = curveService.findCurveData(datasetId);

        if (range.isUnbounded()) {
            return new DatasetCurvesDTO(dataset.getId(), dataset.getDepthUnit(), dataset.getNullValue(),
                    dataset.getDepths(), curves);
        }

        // The positions of the depths inside the range. The same positions are taken from every curve.
        List<Integer> indexes = range.indexesIn(dataset.getDepths());

        List<CurveDataDTO> filteredCurves = curves.stream()
                .map(curve -> new CurveDataDTO(curve.id(), curve.mnemonic(), curve.unit(),
                        curve.description(), DepthRange.pick(curve.values(), indexes)))
                .toList();

        return new DatasetCurvesDTO(dataset.getId(), dataset.getDepthUnit(), dataset.getNullValue(),
                DepthRange.pick(dataset.getDepths(), indexes), filteredCurves);
    }
}
