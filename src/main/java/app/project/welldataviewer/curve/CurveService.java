package app.project.welldataviewer.curve;


import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CurveService {
    private final CurveRepository curveRepository;

    CurveService(CurveRepository curveRepository){
        this.curveRepository = curveRepository;
    }

    // Curve values are stored inside each curve, so deleting the curves also deletes the values
    @Transactional
    public void deleteCurvesForDataset(Long datasetId){
        curveRepository.deleteById(datasetId);

    }


}
