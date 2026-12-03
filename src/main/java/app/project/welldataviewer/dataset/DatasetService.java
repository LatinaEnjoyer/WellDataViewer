package app.project.welldataviewer.dataset;

import app.project.welldataviewer.importer.ParsedLogMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class DatasetService {

    private final DatasetRepository datasetRepository;
    private final ParsedLogMapper mapper;
    @Autowired
    public DatasetService(DatasetRepository datasetRepository, ParsedLogMapper mapper) {
        this.datasetRepository = datasetRepository;
        this.mapper = mapper;
    }
    public Dataset createDataset(DatasetRequest request){
       Dataset newDataset =  mapper.toDataset(request.log(),request.well(),request.type(),request.fileName());
        return datasetRepository.save(newDataset);
    }
}
