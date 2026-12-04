package app.project.welldataviewer.parser;

public class LogParseException extends RuntimeException {
    private final int lineNumber;   // 0 = not tied to a specific line

    public LogParseException(String message) {
        this(message, 0);
    }

    public LogParseException(String message, int lineNumber) {
        super(lineNumber > 0 ? "line " + lineNumber + ": " + message : message);
        this.lineNumber = lineNumber;
    }

    public int getLineNumber() {
        return lineNumber;
    }
}
