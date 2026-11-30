package app.project.welldataviewer.well;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface WellRepository extends JpaRepository<Well, Long> {

    // Selects straight into the DTO so curve data is never loaded
    @Query("SELECT new app.project.welldataviewer.well.WellListDto(w.id, w.name, w.field) " +
            "FROM Well w ORDER BY w.name")
    List<WellListDto> findAllForList();
}
