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
import java.util.regex.Pattern;

@Service
public class ZoneService {

    // #RGB or #RRGGBB, the formats the log plot can draw
    private static final Pattern HEX_COLOR = Pattern.compile("#([0-9a-fA-F]{3}|[0-9a-fA-F]{6})");

    private final ZoneRepository zoneRepository;
    private final WellRepository wellRepository;

    public ZoneService(ZoneRepository zoneRepository, WellRepository wellRepository) {
        this.zoneRepository = zoneRepository;
        this.wellRepository = wellRepository;
    }

    public Zone addZone(Long wellId, String name, double topDepth, double bottomDepth) {
        return addZone(wellId, name, topDepth, bottomDepth, null);
    }

    // A null or blank color gives the zone the default color
    public Zone addZone(Long wellId, String name, double topDepth, double bottomDepth, String color) {
        requireWellExists(wellId);
        if (topDepth >= bottomDepth) {
            throw new IllegalArgumentException(
                    "Top (" + topDepth + ") must be less than bottom (" + bottomDepth + ")");
        }
        if (!isValidColor(color)) {
            throw new IllegalArgumentException("'" + color + "' is not a valid color, use the format #RRGGBB");
        }
        return zoneRepository.save(new Zone(name, topDepth, bottomDepth, wellId, color));
    }

    // Imports zones from a CSV file with the columns name, top and bottom, and an optional color column.
    // All or nothing: if one line is invalid, none of the zones are saved.
    @Transactional
    public List<Zone> importZonesFromCsv(Long wellId, InputStream csv) throws IOException {
        requireWellExists(wellId);

        CsvTable table = CsvParser.parse(csv);
        table.requireColumns("name", "top", "bottom");
        if (table.rows().isEmpty()) {
            throw new CsvParseException(1, "the file contains no zones");
        }

        boolean hasColorColumn = table.headers().stream().anyMatch("color"::equalsIgnoreCase);

        List<Zone> zones = new ArrayList<>();
        for (CsvRow row : table.rows()) {
            String name = row.getRequired("name");
            double top = row.getRequiredDouble("top");
            double bottom = row.getRequiredDouble("bottom");

            if (top >= bottom) {
                throw new CsvParseException(row.getLineNumber(),
                        "top (" + top + ") must be less than bottom (" + bottom + ")");
            }
            String color = hasColorColumn ? row.get("color") : null;
            if (!isValidColor(color)) {
                throw new CsvParseException(row.getLineNumber(),
                        "'" + color + "' is not a valid color, use the format #RRGGBB");
            }
            zones.add(new Zone(name, top, bottom, wellId, color));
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

    // An empty color is valid, as the zone then gets the default color
    private static boolean isValidColor(String color) {
        return color == null || color.isBlank() || HEX_COLOR.matcher(color.trim()).matches();
    }

    private void requireWellExists(Long wellId) {
        if (!wellRepository.existsById(wellId)) {
            throw new ResourceNotFoundException("Well with id " + wellId + " not found");
        }
    }
}