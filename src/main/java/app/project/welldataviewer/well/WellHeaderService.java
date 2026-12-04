package app.project.welldataviewer.well;

import app.project.welldataviewer.importer.ParsedLogMapper;
import app.project.welldataviewer.parser.HeaderItem;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class WellHeaderService {

    private final WellHeaderRepository wellHeaderRepository;
    private final ParsedLogMapper mapper;

    public WellHeaderService(WellHeaderRepository wellHeaderRepository, ParsedLogMapper mapper) {
        this.wellHeaderRepository = wellHeaderRepository;
        this.mapper = mapper;
    }

    public WellHeader createWellHeader(WellHeaderRequest request){
        WellHeader header = wellHeaderRepository.findById(request.well().getId())
                .orElseGet(() -> new WellHeader(request.well()));
        List<HeaderItem> unmapped = mapper.applyHeader(request.log(), header);
        wellHeaderRepository.save(header);
        return header;
    }
    // WellHeader uses the well's id as its own id
    @Transactional
    public void deleteForWell(Long wellId){
        wellHeaderRepository.deleteById(wellId);
    }
}
