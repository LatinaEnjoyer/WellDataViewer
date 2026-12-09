package app.project.welldataviewer.dataset;

import app.project.welldataviewer.curve.CurveDataDTO;
import app.project.welldataviewer.curve.CurveService;
import app.project.welldataviewer.exception.ResourceNotFoundException;
import app.project.welldataviewer.importer.ParsedLogMapper;
import app.project.welldataviewer.surveypoint.SurveyPointService;
import app.project.welldataviewer.zone.Zone;
import app.project.welldataviewer.zone.ZoneRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class DatasetService {

    private final DatasetRepository datasetRepository;
    private final ParsedLogMapper mapper;
    private final CurveService curveService;
    private final SurveyPointService surveyPointService;
    private final ZoneRepository zoneRepository;

    @Autowired
    public DatasetService(DatasetRepository datasetRepository, ParsedLogMapper mapper, CurveService curveService, SurveyPointService surveyPointService, ZoneRepository zoneRepository) {
        this.datasetRepository = datasetRepository;
        this.mapper = mapper;
        this.curveService = curveService;
        this.surveyPointService = surveyPointService;
        this.zoneRepository = zoneRepository;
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

    // from/to or zoneId limit the result to a depth interval. Without them, all depths are returned.
    @Transactional(readOnly = true)
    public DatasetCurvesDTO findCurves(Long datasetId, Double from, Double to, Long zoneId) {
        Dataset dataset = datasetRepository.findById(datasetId)
                .orElseThrow(() -> new ResourceNotFoundException("Dataset with id " + datasetId + " not found"));
        DepthRange range = resolveRange(dataset, from, to, zoneId);
        List<CurveDataDTO> curves = curveService.findCurveData(datasetId);

        if (range.isUnbounded()) {
            return new DatasetCurvesDTO(dataset.getId(), dataset.getDepthUnit(), dataset.getNullValue(),
                    dataset.getDepths(), curves);
        }

        // The positions of the depths inside the range. The same positions are taken from every curve.
        List<Integer> indexes = indexesInRange(dataset.getDepths(), range);

        List<CurveDataDTO> filteredCurves = curves.stream()
                .map(curve -> new CurveDataDTO(curve.id(), curve.mnemonic(), curve.unit(),
                        curve.description(), pick(curve.values(), indexes)))
                .toList();

        return new DatasetCurvesDTO(dataset.getId(), dataset.getDepthUnit(), dataset.getNullValue(),
                pick(dataset.getDepths(), indexes), filteredCurves);
    }

    // A zone is turned into the range from its top to its bottom
    private DepthRange resolveRange(Dataset dataset, Double from, Double to, Long zoneId) {
        if (zoneId == null) {
            return new DepthRange(from, to);
        }
        if (from != null || to != null) {
            throw new IllegalArgumentException("use either zoneId or from/to, not both");
        }
        Zone zone = zoneRepository.findById(zoneId)
                .orElseThrow(() -> new ResourceNotFoundException("Zone with id " + zoneId + " not found"));
        if (!zone.getWellId().equals(dataset.getWell().getId())) {
            throw new IllegalArgumentException("zone " + zoneId + " does not belong to the well of dataset " + dataset.getId());
        }
        return new DepthRange(zone.getTopDepth(), zone.getBottomDepth());
    }

    private List<Integer> indexesInRange(List<Double> depths, DepthRange range) {
        List<Integer> indexes = new ArrayList<>();
        for (int i = 0; i < depths.size(); i++) {
            if (range.contains(depths.get(i))) {
                indexes.add(i);
            }
        }
        return indexes;
    }

    // Takes the values at the given positions, in the same order
    private List<Double> pick(List<Double> values, List<Integer> indexes) {
        List<Double> picked = new ArrayList<>(indexes.size());
        for (int index : indexes) {
            picked.add(values.get(index));
        }
        return picked;
    }
}
