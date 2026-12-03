package app.project.welldataviewer.curve;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CurveRepository extends JpaRepository<Curve, Long> {

    List<Curve> findAllByDataset_Id(Long datasetId);

    void deleteByDataset_Id(Long datasetId);
}
