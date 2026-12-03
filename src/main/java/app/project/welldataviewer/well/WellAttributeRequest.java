package app.project.welldataviewer.well;

import app.project.welldataviewer.parser.HeaderItem;

import java.util.List;

public record WellAttributeRequest(List<HeaderItem> unmapped, Well well, Long datasetId) {
}
