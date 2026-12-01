package app.project.welldataviewer.parser.las;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.Reader;
import java.util.ArrayList;
import java.util.List;


class LasSectionParser {

    LasSections parse(Reader reader){
        List<NumberedLine> version    = new ArrayList<>();
        List<NumberedLine> well       = new ArrayList<>();
        List<NumberedLine> curves     = new ArrayList<>();
        List<NumberedLine> parameters = new ArrayList<>();
        List<NumberedLine> data       = new ArrayList<>();
        List<String> other            = new ArrayList<>();

        try(BufferedReader in = new BufferedReader(reader)){
            String line;
            int lineNumber = 0;
            char currentSection = ' ';
            boolean seenData = false;
            while((line = in.readLine()) != null){
            lineNumber++;
            String trimmed = line.strip();
            //skips comments and blank lines
            if(trimmed.isEmpty() || trimmed.startsWith("#")){
                continue;
            }
            //finds currentSection and checks for ~A section in file
            if(trimmed.startsWith("~")){
                currentSection = trimmed.length() > 1 ? Character.toUpperCase(trimmed.charAt(1)) : '?';
                if(currentSection == 'A') seenData = true;
                continue;
            }
            //Adds the line to the correct section
            switch(currentSection){
                case ' ' -> throw new LasParseException("text before section",lineNumber);
                case 'V' -> version.add(new NumberedLine(lineNumber,line));
                case 'W' -> well.add(new NumberedLine(lineNumber,line));
                case 'C' -> curves.add(new NumberedLine(lineNumber,line));
                case 'P' -> parameters.add(new NumberedLine(lineNumber,line));
                case 'A' -> data.add(new NumberedLine(lineNumber,line));
                case 'O' -> other.add(trimmed);
            }
        }
            //throw exception if ~A section is missing
            if (!seenData) {
                throw new LasParseException("missing ~A section", lineNumber);
            }
            return new LasSections(version, well, curves, parameters,
                    String.join("\n", other), data);

        }catch(IOException e){
            throw  new LasParseException("could not read file "+ e.getMessage(),0);
        }
    }

}
