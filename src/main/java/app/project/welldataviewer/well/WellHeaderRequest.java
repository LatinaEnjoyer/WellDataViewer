package app.project.welldataviewer.well;

import app.project.welldataviewer.parser.ParsedLog;

public record WellHeaderRequest(ParsedLog log, Well well) {
}
