package app.project.welldataviewer.curve;

import app.project.welldataviewer.importer.ParsedLogMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

    public int createCurves(CurveRequest request) {
        List<Curve> curves = mapper.toCurves(request.log(), request.dataset());
        curveRepository.saveAll(curves);
        return curves.size();
    }

    // Curve values are stored inside each curve, so deleting the curves also deletes the values
    @Transactional
    public void deleteCurvesForDataset(Long datasetId) {
        curveRepository.deleteByDataset_Id(datasetId);
    }
    @Transactional(readOnly = true)
    public List<CurveDataDTO> findCurveData(Long datasetId) {
        return curveRepository.findByDataset_Id(datasetId).stream()
                .map(curve -> new CurveDataDTO(curve.getId(), curve.getMnemonic(), curve.getUnit(),
                        curve.getDescription(), curve.getCurveValues()))
                .toList();
    }

}
