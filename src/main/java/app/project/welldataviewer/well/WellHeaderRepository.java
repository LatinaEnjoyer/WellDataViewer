package app.project.welldataviewer.well;

import org.springframework.data.jpa.repository.JpaRepository;

public interface WellHeaderRepository extends JpaRepository<WellHeader,Long> {
    void deleteByWellId(Long wellId);
}
