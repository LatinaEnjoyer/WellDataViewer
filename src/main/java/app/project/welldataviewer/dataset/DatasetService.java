package app.project.welldataviewer.dataset;

import app.project.welldataviewer.curve.CurveService;
import app.project.welldataviewer.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class DatasetService {

    private final DatasetRepository datasetRepository;
    private final CurveService curveService;

    DatasetService(DatasetRepository datasetRepository, CurveService curveService){
        this.datasetRepository = datasetRepository;
        this.curveService = curveService;
    }
    public void delete(Long id){
        if (!datasetRepository.existsById(id)){
            throw new ResourceNotFoundException("Dataset with id " + id + " not found");
        }
        curveService.deleteCurvesForDataset(id);
        datasetRepository.deleteById(id);
    }

    // Called when a well is deleted
    public void deleteDatasetsForWell(Long wellId){
        for (Dataset dataset : datasetRepository.findAllByWell_Id(wellId)){
            curveService.deleteCurvesForDataset(dataset.id);
            datasetRepository.delete(dataset);

        }
    }
}
