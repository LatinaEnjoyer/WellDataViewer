package app.project.welldataviewer.well;

import app.project.welldataviewer.importer.ParsedLogMapper;
import app.project.welldataviewer.parser.HeaderItem;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class WellAttributeService {

    private final WellAttributeRepository wellAttributeRepository;
    private final ParsedLogMapper mapper;

    public WellAttributeService(WellAttributeRepository wellAttributeRepository, ParsedLogMapper mapper) {
        this.wellAttributeRepository = wellAttributeRepository;
        this.mapper = mapper;
    }

    public void createWellHeaderAttribute(WellAttributeRequest request){
        wellAttributeRepository.saveAll(mapper.toWellAttributes(request.unmapped(), request.well(), request.datasetId()));
    }
    @Transactional
    public void deleteForWell(Long wellId){
        wellAttributeRepository.deleteByWell_Id(wellId);
    }
}
