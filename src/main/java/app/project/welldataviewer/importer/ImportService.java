package app.project.welldataviewer.importer;

import app.project.welldataviewer.curve.Curve;
import app.project.welldataviewer.curve.CurveRepository;
import app.project.welldataviewer.curve.CurveRequest;
import app.project.welldataviewer.curve.CurveService;
import app.project.welldataviewer.dataset.*;
import app.project.welldataviewer.exception.ResourceNotFoundException;
import app.project.welldataviewer.parser.HeaderItem;
import app.project.welldataviewer.parser.LogFileParser;
import app.project.welldataviewer.parser.LogParseException;
import app.project.welldataviewer.parser.ParsedLog;
import app.project.welldataviewer.parser.csv.CsvParser;
import app.project.welldataviewer.surveypoint.SurveyPointRepository;
import app.project.welldataviewer.surveypoint.SurveyPointRequest;
import app.project.welldataviewer.surveypoint.SurveyPointService;
import app.project.welldataviewer.well.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;

@Service
public class ImportService {
    private final WellService wellService;
    private final DatasetService datasetService;
    private final CurveService curveService;
    private final SurveyPointService surveyPointService;
    private final WellHeaderService wellHeaderService;
    private final WellAttributeService wellAttributeService;
    private final List<LogFileParser> parsers;
    private final ParsedLogMapper mapper;
    private final CsvLogConverter csvLogConverter;


    public ImportService(WellService wellService,
                         DatasetRepository datasetRepository, DatasetService datasetService,
                         WellHeaderRepository wellHeaderRepository,
                         WellAttributeRepository wellAttributeRepository,
                         List<LogFileParser> parsers,
                         ParsedLogMapper mapper, CurveService curveService, SurveyPointService surveyPointService, WellHeaderService wellHeaderService, WellAttributeService wellAttributeService,
                         CsvLogConverter csvLogConverter) {
        this.wellService = wellService;
        this.datasetService = datasetService;
        this.surveyPointService = surveyPointService;
        this.wellHeaderService = wellHeaderService;
        this.wellAttributeService = wellAttributeService;
        this.parsers = parsers;
        this.mapper = mapper;
        this.curveService = curveService;
        this.csvLogConverter = csvLogConverter;
    }

    @Transactional
    public ImportResult importFile(Long wellId, String fileName, InputStream in, DatasetType type) {
        Well well = wellService.findWell(wellId);
        ParsedLog log = findParser(fileName)
                .parse(new InputStreamReader(in, StandardCharsets.UTF_8));
        return saveLog(well, fileName, log, type);
    }

    // CSV files have no fixed depth column, so the user chooses it
    @Transactional
    public ImportResult importCsv(Long wellId, String fileName, InputStream in,
                                  DatasetType type, String depthColumn) throws IOException {
        Well well = wellService.findWell(wellId);
        ParsedLog log = csvLogConverter.toParsedLog(CsvParser.parse(in), depthColumn);
        return saveLog(well, fileName, log, type);
    }

    // Saves a parsed file, no matter which format it came from
    private ImportResult saveLog(Well well, String fileName, ParsedLog log, DatasetType type) {
        List<String> warnings = mapper.checkWellName(log, well);
        Dataset dataset = datasetService.createDataset(new DatasetRequest(log, well, type, fileName));
        //checks for types and saves correct
        int curveCount = 0;
        if (type.equals(DatasetType.SURVEY)) {
            surveyPointService.createSurveyPoint(new SurveyPointRequest(log, dataset, type));
        } else {
            curveCount = curveService.createCurves(new CurveRequest(log, dataset));
        }
        WellHeader header = wellHeaderService.createWellHeader(new WellHeaderRequest(log, well));
        List<HeaderItem> unmapped = mapper.applyHeader(log, header);
        wellAttributeService.createWellHeaderAttribute(new WellAttributeRequest(unmapped, well, dataset.getId()));

        return new ImportResult(dataset.getId(), curveCount, dataset.getSampleCount(), warnings);
    }

    private LogFileParser findParser(String fileName) {
        for (LogFileParser parser : parsers) {
            if (parser.supports(fileName)) {
                return parser;
            }
        }
        throw new LogParseException("unsupported file type: " + fileName);
    }


}
