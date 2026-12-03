package app.project.welldataviewer.surveypoint;

import app.project.welldataviewer.dataset.Dataset;
import app.project.welldataviewer.dataset.DatasetType;
import app.project.welldataviewer.parser.ParsedLog;

public record SurveyPointRequest(ParsedLog log, Dataset dataset, DatasetType type) {
}
