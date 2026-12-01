package app.project.welldataviewer.zone;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ZoneRepository extends JpaRepository<Zone, Long> {

    List<Zone> findByWellId(Long wellId);

    void deleteByWellId(Long wellId);
}