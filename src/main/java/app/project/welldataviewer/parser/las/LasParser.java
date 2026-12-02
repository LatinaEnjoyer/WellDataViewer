package app.project.welldataviewer.parser.las;

import app.project.welldataviewer.parser.HeaderItem;
import app.project.welldataviewer.parser.ParsedLog;

import java.io.Reader;
import java.util.ArrayList;
import java.util.List;

public class LasParser {

    private final LasSectionParser sectionParser = new LasSectionParser();
    private final LasHeaderLineParser headerParser = new LasHeaderLineParser();
    private final LasDataParser dataParser= new LasDataParser();

    ParsedLog parse(Reader reader){
       LasSections sections = sectionParser.parse(reader);

        List<HeaderItem> version = parseHeaders(sections.version());
        List<HeaderItem> well = parseHeaders(sections.well());
        List<HeaderItem> curves = parseHeaders(sections.curves());
        List<HeaderItem> parameters = parseHeaders(sections.parameters());

        double nullValue = findNullValue(well);
        double[][] values = dataParser.parse(sections.data(),curves.size(),nullValue);

        return new ParsedLog(version,well,curves,parameters,sections.other(),values);
    }

    private List<HeaderItem> parseHeaders(List<NumberedLine> lines){
        List<HeaderItem> parsedSection = new ArrayList<>();
        for(NumberedLine line : lines){
            HeaderItem item = headerParser.parse(line.text(),line.lineNumber());
            parsedSection.add(item);
        }
        return parsedSection;
    }

    private double findNullValue(List<HeaderItem> well){
        for(HeaderItem item : well){
            if(item.mnemonic().equalsIgnoreCase("NULL")){
                try{ return Double.parseDouble(item.value());}catch(NumberFormatException e){
                    throw new LasParseException("invalid NULL value in ~W section: "+item.value(),0);
                }
            }
        }
        throw new LasParseException("missing NULL in ~W section", 0);
    }
}
