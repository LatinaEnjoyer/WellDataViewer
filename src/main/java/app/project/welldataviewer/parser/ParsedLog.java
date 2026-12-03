package app.project.welldataviewer.parser;

import java.util.List;

public record ParsedLog(List<HeaderItem> version,
                        List<HeaderItem> well,
                        List<HeaderItem> curves,
                        List<HeaderItem> parameters,
                        String other,
                        double[][] values) {
}
