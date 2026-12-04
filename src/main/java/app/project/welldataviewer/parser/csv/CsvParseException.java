package app.project.welldataviewer.parser.csv;

// Extends IllegalArgumentException, as an invalid file is invalid user input
public class    CsvParseException extends IllegalArgumentException {

    private final int lineNumber;

    public CsvParseException(int lineNumber, String message) {
        super("Line " + lineNumber + ": " + message);
        this.lineNumber = lineNumber;
    }

    public int getLineNumber() {
        return lineNumber;
    }
}