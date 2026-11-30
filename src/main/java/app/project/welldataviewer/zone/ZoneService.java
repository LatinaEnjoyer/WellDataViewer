package app.project.welldataviewer.zone;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ZoneService {

    private final ZoneRepository zoneRepository;

    public ZoneService(ZoneRepository zoneRepository) {
        this.zoneRepository = zoneRepository;
    }

    public Zone addZone(Long wellId, String name, double topDepth, double bottomDepth) {
        if (topDepth >= bottomDepth) {
            throw new IllegalArgumentException(
                    "Top (" + topDepth + ") skal være mindre end bund (" + bottomDepth + ")");
        }
        return zoneRepository.save(new Zone(name, topDepth, bottomDepth, wellId));
    }

    public List<Zone> getZonesForWell(Long wellId) {
        return zoneRepository.findByWellId(wellId);
    }

    // Skal kaldes, når en brønd slettes (US-08), da databasen ikke selv sletter zonerne
    @Transactional
    public void deleteZonesForWell(Long wellId) {
        zoneRepository.deleteByWellId(wellId);
    }
}