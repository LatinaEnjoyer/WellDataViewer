package app.project.welldataviewer.curve;

import app.project.welldataviewer.dataset.Dataset;
import app.project.welldataviewer.dataset.DatasetType;
import app.project.welldataviewer.importer.ParsedLogMapper;
import app.project.welldataviewer.parser.ParsedLog;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class CurveService {
     private final CurveRepository curveRepository;
    private final ParsedLogMapper mapper;

     @Autowired
    public CurveService(CurveRepository curveRepository, ParsedLogMapper mapper) {
        this.curveRepository = curveRepository;
        this.mapper = mapper;
    }

    public int createCurves(CurveRequest request){
        List<Curve> curves = mapper.toCurves(request.log(), request.dataset());
        curveRepository.saveAll(curves);
        return curves.size();
    }
}
