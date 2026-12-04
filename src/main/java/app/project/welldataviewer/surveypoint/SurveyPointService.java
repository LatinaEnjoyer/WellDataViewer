package app.project.welldataviewer.surveypoint;

import app.project.welldataviewer.curve.Curve;
import app.project.welldataviewer.dataset.Dataset;
import app.project.welldataviewer.dataset.DatasetType;
import app.project.welldataviewer.importer.ParsedLogMapper;
import app.project.welldataviewer.parser.ParsedLog;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SurveyPointService {

    private final SurveyPointRepository surveyPointRepository;
    private final ParsedLogMapper mapper;

    @Autowired
    public SurveyPointService(SurveyPointRepository surveyPointRepository, ParsedLogMapper mapper) {
        this.surveyPointRepository = surveyPointRepository;
        this.mapper = mapper;
    }

    public int createSurveyPoint(SurveyPointRequest request) {
            surveyPointRepository.saveAll(mapper.toSurveyPoints(request.log(), request.dataset()));
        return 0;
    }

    @Transactional
    public void deleteSurveyPointsForDataset(Long datasetId) {
        surveyPointRepository.deleteByDatasetId(datasetId);
    }
}
