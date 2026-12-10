package app.project.welldataviewer.dataset;

import app.project.welldataviewer.exception.ResourceNotFoundException;
import app.project.welldataviewer.zone.Zone;
import app.project.welldataviewer.zone.ZoneRepository;
import org.springframework.stereotype.Component;

// Turns the filter parameters from a request (from/to or zoneId) into a DepthRange.
// Used by both the curve data and the statistics endpoints, so they always filter the same way.
@Component
public class DepthRangeResolver {

    private final ZoneRepository zoneRepository;

    public DepthRangeResolver(ZoneRepository zoneRepository) {
        this.zoneRepository = zoneRepository;
    }

    // A zone is turned into the range from its top to its bottom
    public DepthRange resolve(Dataset dataset, Double from, Double to, Long zoneId) {
        if (zoneId == null) {
            return new DepthRange(from, to);
        }
        if (from != null || to != null) {
            throw new IllegalArgumentException("use either zoneId or from/to, not both");
        }
        Zone zone = zoneRepository.findById(zoneId)
                .orElseThrow(() -> new ResourceNotFoundException("Zone with id " + zoneId + " not found"));
        if (!zone.getWellId().equals(dataset.getWell().getId())) {
            throw new IllegalArgumentException("zone " + zoneId + " does not belong to the well of dataset " + dataset.getId());
        }
        return new DepthRange(zone.getTopDepth(), zone.getBottomDepth());
    }
}
