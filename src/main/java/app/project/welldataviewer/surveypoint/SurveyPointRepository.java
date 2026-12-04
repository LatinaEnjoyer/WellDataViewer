package app.project.welldataviewer.surveypoint;

import org.springframework.data.jpa.repository.JpaRepository;

public interface SurveyPointRepository extends JpaRepository<SurveyPoint,Long> {
    void deleteByDatasetId(Long datasetId);
}
