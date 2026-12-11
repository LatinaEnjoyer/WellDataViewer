package app.project.welldataviewer.well;

import org.springframework.data.jpa.repository.JpaRepository;

public interface WellAttributeRepository extends JpaRepository<WellAttribute,Long> {
    void deleteByWell_Id(Long wellId);
}
