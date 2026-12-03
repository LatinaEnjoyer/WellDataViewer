package app.project.welldataviewer.dataset;

import app.project.welldataviewer.curve.CurveService;
import app.project.welldataviewer.exception.ResourceNotFoundException;
import app.project.welldataviewer.importer.ParsedLogMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DatasetService {

    private final DatasetRepository datasetRepository;
    private final ParsedLogMapper mapper;
    private final CurveService curveService;

    @Autowired
    public DatasetService(DatasetRepository datasetRepository, ParsedLogMapper mapper, CurveService curveService) {
        this.datasetRepository = datasetRepository;
        this.mapper = mapper;
        this.curveService = curveService;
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
        datasetRepository.deleteById(id);
    }

    // Called when a well is deleted
    @Transactional
    public void deleteDatasetsForWell(Long wellId) {
        for (Dataset dataset : datasetRepository.findAllByWell_Id(wellId)) {
            curveService.deleteCurvesForDataset(dataset.getId());
            datasetRepository.delete(dataset);
        }
    }
}
