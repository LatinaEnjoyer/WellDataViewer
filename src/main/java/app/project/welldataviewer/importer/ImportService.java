package app.project.welldataviewer.importer;

import app.project.welldataviewer.dataset.*;
import app.project.welldataviewer.exception.ResourceNotFoundException;
import app.project.welldataviewer.parser.HeaderItem;
import app.project.welldataviewer.parser.LogFileParser;
import app.project.welldataviewer.parser.LogParseException;
import app.project.welldataviewer.parser.ParsedLog;
import app.project.welldataviewer.well.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.NoSuchElementException;

@Service
public class ImportService {
    private final WellRepository wellRepository;
    private final DatasetRepository datasetRepository;
    private final CurveRepository curveRepository;
    private final SurveyPointRepository surveyPointRepository;
    private final WellHeaderRepository wellHeaderRepository;
    private final WellAttributeRepository wellAttributeRepository;
    private final List<LogFileParser> parsers;
    private final ParsedLogMapper mapper;


    public ImportService(WellRepository wellRepository,
                         DatasetRepository datasetRepository,
                         CurveRepository curveRepository,
                         SurveyPointRepository surveyPointRepository,
                         WellHeaderRepository wellHeaderRepository,
                         WellAttributeRepository wellAttributeRepository,
                         List<LogFileParser> parsers,
                         ParsedLogMapper mapper) {
        this.wellRepository = wellRepository;
        this.datasetRepository = datasetRepository;
        this.curveRepository = curveRepository;
        this.surveyPointRepository = surveyPointRepository;
        this.wellHeaderRepository = wellHeaderRepository;
        this.wellAttributeRepository = wellAttributeRepository;
        this.parsers = parsers;
        this.mapper = mapper;
    }

    @Transactional
    public ImportResult importFile(Long wellId, String fileName, InputStream in, DatasetType type) {
        Well well = findWell(wellId);
        ParsedLog log = findParser(fileName)
                .parse(new InputStreamReader(in, StandardCharsets.UTF_8));

        List<String> warnings = mapper.checkWellName(log, well);
        Dataset dataset = datasetRepository.save(mapper.toDataset(log, well, type, fileName));

        int curveCount = saveData(log, dataset, type);
        saveHeader(log, well, dataset);

        return new ImportResult(dataset.getId(), curveCount, dataset.getSampleCount(), warnings);
    }

    private Well findWell(Long wellId) {
        return wellRepository.findById(wellId)
                .orElseThrow(() -> new ResourceNotFoundException("well " + wellId + " not found"));
    }

    private LogFileParser findParser(String fileName) {
        for (LogFileParser parser : parsers) {
            if (parser.supports(fileName)) {
                return parser;
            }
        }
        throw new LogParseException("unsupported file type: " + fileName);
    }

    private int saveData(ParsedLog log, Dataset dataset, DatasetType type) {
        if (type == DatasetType.SURVEY) {
            surveyPointRepository.saveAll(mapper.toSurveyPoints(log, dataset));
            return 0;
        }
        List<Curve> curves = mapper.toCurves(log, dataset);
        curveRepository.saveAll(curves);
        return curves.size();
    }

    private void saveHeader(ParsedLog log, Well well, Dataset dataset) {
        WellHeader header = wellHeaderRepository.findById(well.getId())
                .orElseGet(() -> new WellHeader(well));
        List<HeaderItem> unmapped = mapper.applyHeader(log, header);
        wellHeaderRepository.save(header);
        wellAttributeRepository.saveAll(mapper.toWellAttributes(unmapped, well, dataset.getId()));
    }


}
