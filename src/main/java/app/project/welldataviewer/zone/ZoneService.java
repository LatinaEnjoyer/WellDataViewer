package app.project.welldataviewer.zone;

import app.project.welldataviewer.parser.csv.CsvParseException;
import app.project.welldataviewer.parser.csv.CsvParser;
import app.project.welldataviewer.parser.csv.CsvRow;
import app.project.welldataviewer.parser.csv.CsvTable;
import app.project.welldataviewer.exception.ResourceNotFoundException;
import app.project.welldataviewer.well.WellRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

@Service
public class ZoneService {

    private final ZoneRepository zoneRepository;
    private final WellRepository wellRepository;

    public ZoneService(ZoneRepository zoneRepository, WellRepository wellRepository) {
        this.zoneRepository = zoneRepository;
        this.wellRepository = wellRepository;
    }

    public Zone addZone(Long wellId, String name, double topDepth, double bottomDepth) {
        requireWellExists(wellId);
        if (topDepth >= bottomDepth) {
            throw new IllegalArgumentException(
                    "Top (" + topDepth + ") must be less than bottom (" + bottomDepth + ")");
        }
        return zoneRepository.save(new Zone(name, topDepth, bottomDepth, wellId));
    }

    // Imports zones from a CSV file with the columns name, top and bottom.
    // All or nothing: if one line is invalid, none of the zones are saved.
    @Transactional
    public List<Zone> importZonesFromCsv(Long wellId, InputStream csv) throws IOException {
        requireWellExists(wellId);

        CsvTable table = CsvParser.parse(csv);
        table.requireColumns("name", "top", "bottom");
        if (table.rows().isEmpty()) {
            throw new CsvParseException(1, "the file contains no zones");
        }

        List<Zone> zones = new ArrayList<>();
        for (CsvRow row : table.rows()) {
            String name = row.getRequired("name");
            double top = row.getRequiredDouble("top");
            double bottom = row.getRequiredDouble("bottom");

            if (top >= bottom) {
                throw new CsvParseException(row.getLineNumber(),
                        "top (" + top + ") must be less than bottom (" + bottom + ")");
            }
            zones.add(new Zone(name, top, bottom, wellId));
        }
        return zoneRepository.saveAll(zones);
    }

    public List<Zone> getZonesForWell(Long wellId) {
        requireWellExists(wellId);
        return zoneRepository.findByWellId(wellId);
    }

    // Must be called when a well is deleted (US-08), as the database does not delete the zones itself
    @Transactional
    public void deleteZonesForWell(Long wellId) {
        zoneRepository.deleteByWellId(wellId);
    }

    private void requireWellExists(Long wellId) {
        if (!wellRepository.existsById(wellId)) {
            throw new ResourceNotFoundException("Well with id " + wellId + " not found");
        }
    }
}