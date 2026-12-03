package app.project.welldataviewer.parser;

import java.io.Reader;

public interface LogFileParser {
    boolean supports(String fileName);
    ParsedLog parse(Reader reader);
}
