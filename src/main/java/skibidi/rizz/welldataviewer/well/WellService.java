package skibidi.rizz.welldataviewer.well;

import org.springframework.stereotype.Service;

@Service
class WellService {

    WellResponse create(WellRequest wellRequest) {
        return WellMapper.toResponse(wellRequest);
    }
}
