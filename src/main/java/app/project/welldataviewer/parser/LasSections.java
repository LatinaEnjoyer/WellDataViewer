package app.project.welldataviewer.parser;

import java.util.List;

public record LasSections(List<NumberedLine> version, List<NumberedLine> well,
                          List<NumberedLine> curves, List<NumberedLine> parameters,
                          String other, List<NumberedLine> data) {
}
