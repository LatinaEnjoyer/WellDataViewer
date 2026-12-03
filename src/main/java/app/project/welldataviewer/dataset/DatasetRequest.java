package app.project.welldataviewer.dataset;

import app.project.welldataviewer.parser.ParsedLog;
import app.project.welldataviewer.well.Well;

public record DatasetRequest(ParsedLog log, Well well,DatasetType type,String fileName) {
}
