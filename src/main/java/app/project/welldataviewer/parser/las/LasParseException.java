package app.project.welldataviewer.parser.las;

class LasParseException extends LogParseException {

    private final int lineNumber;

    LasParseException(String message, int lineNumber) {
        super("Line " + lineNumber + ": " + message);
        this.lineNumber = lineNumber;
    }

    int getLineNumber() {
        return lineNumber;
    }
}
