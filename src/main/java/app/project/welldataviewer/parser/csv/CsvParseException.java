package app.project.welldataviewer.parser.csv;

// Arver fra IllegalArgumentException, så eksisterende fejlhåndtering (400 Bad Request) virker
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