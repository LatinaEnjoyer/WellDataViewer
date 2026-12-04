package app.project.welldataviewer.parser.las;

import app.project.welldataviewer.parser.HeaderItem;

class LasHeaderLineParser {

     HeaderItem parse(String line, int lineNumber){
        if (line == null || line.isBlank()) {
            throw new LasParseException("empty header line", lineNumber);
        }
        int dot = line.indexOf('.');
        if (dot == -1) {
            throw new LasParseException("missing '.' after mnemonic", lineNumber);
        }
        int separator = findColonSeparator(line, dot + 1, lineNumber);
        int unitEnd   = findUnitEnd(line, dot + 1, separator);


        return new HeaderItem(
                line.substring(0,dot).strip(),
                line.substring(dot+1,unitEnd),
                line.substring(unitEnd, separator).strip(),
                line.substring(separator+1).strip());
    }

    private int findColonSeparator(String line, int fromIndex, int lineNumber) {
        int separator = line.indexOf(':', fromIndex);
        if (separator == -1) {
            throw new LasParseException("missing ':' before description", lineNumber);
        }
        return separator;
    }
    private int findUnitEnd(String line, int fromIndex, int separator) {
        for (int i = fromIndex; i < separator; i++) {
            if (Character.isWhitespace(line.charAt(i))) {
                return i;
            }
        }
        return separator;
    }
}
