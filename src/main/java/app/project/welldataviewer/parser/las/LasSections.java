package app.project.welldataviewer.parser.las;

import java.util.List;

record LasSections(List<NumberedLine> version, List<NumberedLine> well,
                          List<NumberedLine> curves, List<NumberedLine> parameters,
                          String other, List<NumberedLine> data, boolean hasDataSection) {
}
