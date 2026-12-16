package app.project.welldataviewer.curve;


import app.project.welldataviewer.dataset.DepthRange;
import app.project.welldataviewer.exception.ResourceNotFoundException;
import app.project.welldataviewer.importer.ParsedLogMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

    @Transactional(readOnly = true)
    public CrossPlotDTO matchCurvesForCrossPlot(Long xCurveId, Long yCurveId, Long datasetId){
        return matchCurvesForCrossPlot(xCurveId, yCurveId, datasetId, new DepthRange(null, null));
    }

    // Only depths inside the range are used, so the points and the regression follow the depth filter
    @Transactional(readOnly = true)
    public CrossPlotDTO matchCurvesForCrossPlot(Long xCurveId, Long yCurveId, Long datasetId, DepthRange range){
        Curve xCurve = curveRepository.findByIdAndDataset_id(xCurveId, datasetId).orElseThrow(() -> new ResourceNotFoundException("Curve " + xCurveId + " not found in dataset "+ datasetId));
        Curve yCurve = curveRepository.findByIdAndDataset_id(yCurveId, datasetId).orElseThrow(() -> new ResourceNotFoundException("Curve " + yCurveId + " not found in dataset "+ datasetId));
        double nullValue = xCurve.getDataset().getNullValue();
        List<Double> depths = xCurve.getDataset().getDepths();
        List<Double> xValues = xCurve.getCurveValues();
        List<Double> yValues = yCurve.getCurveValues();

        List<Double> xAxis = new ArrayList<>();
        List<Double> yAxis = new ArrayList<>();
        List<Double> filteredDepths = new ArrayList<>();

        if(depths.size() != xValues.size() || depths.size() != yValues.size()){
            throw new IllegalStateException("Curve lengths do not match dataset depths");
        }
        for(int i = 0; i < depths.size(); i++ ){
            Double depth = depths.get(i);
            Double x = xValues.get(i);
            Double y = yValues.get(i);
            // using isMissing() to check for null values
            if (isMissing(depth, nullValue) || isMissing(x, nullValue) || isMissing(y, nullValue)) {
                continue;
            }else if (!range.isUnbounded() && !range.contains(depth)) {
                continue;
            }else{
                xAxis.add(xValues.get(i));
                yAxis.add(yValues.get(i));
                filteredDepths.add(depths.get(i));
            }
        }
        return new CrossPlotDTO(xCurve.getMnemonic(),xCurve.getUnit(),yCurve.getMnemonic(),yCurve.getUnit(),xAxis,yAxis,filteredDepths);
    }
    private boolean isMissing(Double value, double nullValue) {
        return value == null || value == nullValue;
    }


}
