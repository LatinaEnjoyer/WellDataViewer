package app.project.welldataviewer.curve;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CurveRepository extends JpaRepository<Curve, Long> {

    List<Curve> findByDataset_Id(Long datasetId);

    void deleteByDataset_Id(Long datasetId);

    Optional<Curve> findByIdAndDataset_id(Long CurveId, Long datasetId);
}
