package app.project.welldataviewer.parser.las;

import app.project.welldataviewer.parser.LogParseException;

class LasParseException extends LogParseException {


    LasParseException(String message, int lineNumber) {
        super(message, lineNumber);
    }

}
