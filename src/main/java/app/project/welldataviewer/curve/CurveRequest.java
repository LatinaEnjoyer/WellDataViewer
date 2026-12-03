package app.project.welldataviewer.curve;

import app.project.welldataviewer.dataset.Dataset;
import app.project.welldataviewer.parser.ParsedLog;

public record CurveRequest (ParsedLog log,
                           Dataset dataset){
}
