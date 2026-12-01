package app.project.welldataviewer.parser.las;

public class LasParseException extends RuntimeException {

    private final int lineNumber;

    public LasParseException(String message, int lineNumber) {
        super("Line " + lineNumber + ": " + message);
        this.lineNumber = lineNumber;
    }

    public int getLineNumber() {
        return lineNumber;
    }
}
