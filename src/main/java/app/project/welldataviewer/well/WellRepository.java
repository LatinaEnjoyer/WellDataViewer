package app.project.welldataviewer.well;

import org.springframework.data.jpa.repository.JpaRepository;

public interface WellRepository extends JpaRepository<Well, Long> {

    boolean existsByNameAndIdNot(String name, Long id);
}
